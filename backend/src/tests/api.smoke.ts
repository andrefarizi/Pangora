import assert from 'assert';
import { randomUUID } from 'crypto';
import http from 'http';
import { app } from '../app';
import { closePool, query } from '../db/pool';
import { dateFromPlanLabel, toIsoDate } from '../utils/dates';
import { openInfo } from '../utils/openHours';

async function request(baseUrl: string, path: string, options: RequestInit = {}) {
  const res = await fetch(`${baseUrl}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
  });
  const text = await res.text();
  let json: any = null;
  try {
    json = text ? JSON.parse(text) : null;
  } catch {
    json = { raw: text };
  }
  return { status: res.status, json };
}

async function run() {
  const server = http.createServer(app);
  await new Promise<void>((resolve) => server.listen(0, '127.0.0.1', resolve));
  const addr = server.address() as any;
  const baseUrl = `http://127.0.0.1:${addr.port}/api/v1`;
  let passed = 0;

  const check = (name: string, cond: boolean, detail?: string) => {
    assert(cond, `FAIL: ${name} ${detail || ''}`);
    passed += 1;
    console.log(`  PASS: ${name}`);
  };

  try {
    // 0. Aturan jam buka dan tanggal (tanpa jaringan). 23 Des 2026 = Rabu.
    const at = (d: number, h: number, m = 0) => new Date(2026, 11, d, h, m);
    const daily = { is_open: true, open_time: '07.00', close_time: '21.00', hours_json: [['Setiap hari', '07.00 – 21.00']] };
    check('buka di jam operasional', openInfo(daily, at(23, 12)).isOpen);
    check('tutup di luar jam operasional', openInfo(daily, at(23, 22)).openStatus === 'Buka besok 07.00');
    const weekdays = { ...daily, hours_json: [['Senin – Jumat', '07.00 – 16.00'], ['Sabtu – Minggu', 'Tutup']] };
    check('hari libur warung dihormati', openInfo(weekdays, at(26, 12)).openStatus === 'Buka Senin 07.00');
    const night = { ...daily, hours_json: [['Setiap hari', '17.00 – 01.00']] };
    check('jam lewat tengah malam', openInfo(night, at(23, 0, 30)).isOpen && !openInfo(night, at(23, 2)).isOpen);
    check('ditutup admin', openInfo({ ...daily, is_open: false }, at(23, 12)).openStatus === 'Tutup sementara');
    check('tahun label rencana', toIsoDate(dateFromPlanLabel('Sabtu, 2 Januari', at(30, 9))!) === '2027-01-02');

    // 1. Health
    const health = await request(baseUrl, '/health');
    check('health ok', health.status === 200 && health.json.db === 'connected');

    // 2. Login as Raka
    const login = await request(baseUrl, '/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email: 'raka@email.com', password: 'pangora123' }),
    });
    check('user login', login.status === 200 && Boolean(login.json.accessToken));
    const userAuth = { Authorization: `Bearer ${login.json.accessToken}` };

    // 3. Home & Menus
    const home = await request(baseUrl, '/home', { headers: userAuth });
    check('home returns menus & warungs', home.status === 200 && home.json.recommendedMenus.length >= 5 && home.json.nearbyWarungs.length >= 5);

    const search = await request(baseUrl, '/menus/search?q=ayam&maxPrice=15000');
    check('menu search filters', search.status === 200 && search.json.menus.length >= 1);

    // 4. Warungs nearby & route
    const nearby = await request(baseUrl, '/warungs/nearby?lat=3.5621&lng=98.6565');
    check('warungs nearby Haversine', nearby.status === 200 && nearby.json.warungs.length >= 6);
    const firstWarungId = nearby.json.warungs[0].id;
    const route = await request(baseUrl, `/warungs/${firstWarungId}/route?mode=walk&originLat=3.5621&originLng=98.6565`);
    check('warung route returns steps', route.status === 200 && route.json.steps.length >= 1 && route.json.distanceMeters > 0);

    // 5. Budget & Expense CRUD
    const sum = await request(baseUrl, '/budget/summary', { headers: userAuth });
    check('budget summary', sum.status === 200 && sum.json.config.dailyBudget > 0);

    const expCreate = await request(baseUrl, '/expenses', {
      method: 'POST',
      headers: userAuth,
      body: JSON.stringify({ title: 'Smoke Test Mie', amount: 7000, mealSlot: 'MALAM', mode: 'MASAK_SENDIRI' }),
    });
    check('expense create', expCreate.status === 201 && Boolean(expCreate.json.expense.id));
    const expId = expCreate.json.expense.id;

    check('expense tanpa menu tidak mengarang gizi', expCreate.json.expense.calories === 0 && expCreate.json.expense.dateLabel === 'Hari ini');

    const clientId = randomUUID();
    const offline = { id: clientId, title: 'Ayam Geprek', amount: 13000, mealSlot: 'SIANG', mode: 'BELI_JADI' };
    const sync1 = await request(baseUrl, '/expenses', { method: 'POST', headers: userAuth, body: JSON.stringify(offline) });
    const sync2 = await request(baseUrl, '/expenses', { method: 'POST', headers: userAuth, body: JSON.stringify(offline) });
    const dup = await query('SELECT COUNT(*)::int AS n FROM expense_logs WHERE id = $1', [clientId]);
    check('kirim ulang catatan offline tidak menggandakan', sync1.status === 201 && sync2.status === 200 && (dup.rows[0] as any).n === 1);
    check('gizi mengikuti menu', sync1.json.expense.calories > 0);
    await request(baseUrl, `/expenses/${clientId}`, { method: 'DELETE', headers: userAuth });
    const zero = await request(baseUrl, '/expenses', { method: 'POST', headers: userAuth, body: JSON.stringify({ title: 'Nol', amount: 0 }) });
    check('expense Rp0 ditolak', zero.status === 400);

    const expDel = await request(baseUrl, `/expenses/${expId}`, { method: 'DELETE', headers: userAuth });
    check('expense delete cleanup', expDel.status === 200);

    // 6. Scan Detect & Match Formula
    const scan = await request(baseUrl, '/scan/detect', {
      method: 'POST',
      body: JSON.stringify({ hints: ['Telur ayam', 'Tempe', 'Bayam'] }),
    });
    check('scan detect fallback', scan.status === 200 && scan.json.ingredients.length >= 3);

    const noPhoto = await request(baseUrl, '/scan/detect', { method: 'POST', body: JSON.stringify({}) });
    check('scan gagal tidak mengarang bahan', noPhoto.json.source === 'unavailable' && noPhoto.json.ingredients.length === 0);

    const match = await request(baseUrl, '/scan/match-recipes', {
      method: 'POST',
      headers: userAuth,
      body: JSON.stringify({ ingredients: ['Telur ayam', 'Tempe', 'Bayam'], remainingDailyBudget: 10000 }),
    });
    check('scan match formula', match.status === 200 && match.json.recipes[0].matchScore > 0);

    // 7. Meal Plan active + Shopping toggle
    const plan = await request(baseUrl, '/meal-plans/active', { headers: userAuth });
    check('meal plan active', plan.status === 200 && plan.json.mealPlan.days.length >= 1);

    const preview = await request(baseUrl, '/meal-plans/generate', {
      method: 'POST',
      headers: userAuth,
      body: JSON.stringify({ daysCount: 3, dailyBudgetIdr: 30000, preview: true }),
    });
    const previewDays = preview.json.mealPlan.days;
    const cost = (d: any) => d.breakfast.price + d.lunch.price + d.dinner.price;
    check('pratinjau rencana 3 hari dalam budget', previewDays.length === 3 && previewDays.every((d: any) => cost(d) <= 30000));
    const planAfter = await request(baseUrl, '/meal-plans/active', { headers: userAuth });
    check('pratinjau tidak mengubah rencana aktif', planAfter.json.mealPlan.id === plan.json.mealPlan.id);

    // 8. Creator Draft -> Submit -> Admin Approve -> Notification -> Cleanup
    const draft = await request(baseUrl, '/recipes', {
      method: 'POST',
      headers: userAuth,
      body: JSON.stringify({
        title: 'Smoke Test Tahu Krispi Hemat',
        shortStory: 'Uji alur kreator ke admin.',
        servings: 2,
        cookTimeMinutes: 15,
        ingredients: [{ name: 'Tahu putih', amount: '4 potong', estimatedPrice: 6000, group: 'Bahan utama' }],
        steps: [{ instruction: 'Goreng tahu hingga renyah.', durationSeconds: 180 }],
      }),
    });
    check('creator draft create', draft.status === 201 && draft.json.recipe.status === 'DRAFT');
    const draftId = draft.json.recipe.id;

    const submit = await request(baseUrl, `/recipes/${draftId}/submit`, { method: 'POST', headers: userAuth });
    check('creator submit in_review', submit.status === 200 && submit.json.status === 'IN_REVIEW');

    // Admin login & RBAC
    const adminBlocked = await request(baseUrl, '/admin/overview', { headers: userAuth });
    check('admin rbac blocks non-admin', adminBlocked.status === 403);

    const adminLogin = await request(baseUrl, '/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email: 'admin@pangora.id', password: 'admin123' }),
    });
    check('admin login', adminLogin.status === 200 && adminLogin.json.user.role === 'SUPER_ADMIN');
    const adminAuth = { Authorization: `Bearer ${adminLogin.json.accessToken}` };

    const overview = await request(baseUrl, '/admin/overview', { headers: adminAuth });
    check('admin overview', overview.status === 200 && overview.json.kpis.totalWarungs >= 10);

    const approve = await request(baseUrl, `/admin/recipes/${draftId}/review`, {
      method: 'PATCH',
      headers: adminAuth,
      body: JSON.stringify({ decision: 'APPROVE', caloriesPerServing: 280 }),
    });
    check('admin approve recipe', approve.status === 200 && approve.json.recipe.status === 'PUBLISHED');

    // Verify notification arrived for Raka
    const notifs = await request(baseUrl, '/notifications', { headers: userAuth });
    check('creator received approval notification', notifs.status === 200 && notifs.json.notifications.some((n: any) => n.refId === draftId));

    const approveAgain = await request(baseUrl, `/admin/recipes/${draftId}/review`, {
      method: 'PATCH',
      headers: adminAuth,
      body: JSON.stringify({ decision: 'APPROVE' }),
    });
    check('resep terbit tidak bisa disetujui lagi', approveAgain.status === 409);
    const noReason = await request(baseUrl, `/admin/recipes/${draftId}/review`, {
      method: 'PATCH',
      headers: adminAuth,
      body: JSON.stringify({ decision: 'REJECT' }),
    });
    check('menolak resep wajib beralasan', noReason.status === 400);

    // Hak akses per peran
    const loginAs = async (email: string, password: string) => {
      const res = await request(baseUrl, '/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) });
      return { Authorization: `Bearer ${res.json.accessToken}` };
    };
    const modAuth = await loginAs('mod@pangora.id', 'mod123');
    const dataAuth = await loginAs('data@pangora.id', 'data123');
    const statusOf = async (path: string, headers: Record<string, string>) => (await request(baseUrl, path, { headers })).status;
    check('moderator hanya modul konten', (await statusOf('/admin/reports', modAuth)) === 200 && (await statusOf('/admin/ingredients', modAuth)) === 403 && (await statusOf('/admin/settings', modAuth)) === 403);
    check('admin data hanya modul data', (await statusOf('/admin/ingredients', dataAuth)) === 200 && (await statusOf('/admin/users', dataAuth)) === 403);

    const patch = (path: string, headers: Record<string, string>, body: unknown, method = 'PATCH') =>
      request(baseUrl, path, { method, headers, body: JSON.stringify(body) });
    const adminId = adminLogin.json.user.id;
    check('moderator tidak bisa memblokir admin', (await patch(`/admin/users/${adminId}/status`, modAuth, { accountStatus: 'BLOCKED' })).status === 403);
    check('admin tidak bisa memblokir diri sendiri', (await patch(`/admin/users/${adminId}/status`, adminAuth, { accountStatus: 'BLOCKED' })).status === 400);
    check('pengaturan di luar batas ditolak', (await patch('/admin/settings', adminAuth, { stale_price_days: -5 }, 'PUT')).status === 400);
    const google = await request(baseUrl, '/auth/google', { method: 'POST', body: JSON.stringify({ email: 'raka@email.com' }) });
    check('masuk Google tanpa verifikasi ditutup', google.status === 501 && !google.json.accessToken);

    // 9. Akun baru: verifikasi, data kosong, rencana sendiri, reset kata sandi
    const email = `smoke.${Date.now()}@pangora.test`;
    const json = (body: unknown) => ({ method: 'POST', body: JSON.stringify(body) });
    try {
      const reg = await request(baseUrl, '/auth/register', json({ fullName: 'Smoke Baru', email, password: 'awal12345' }));
      const forgotFirst = await request(baseUrl, '/auth/forgot-password', json({ email }));
      const cross = await request(baseUrl, '/auth/verify-otp', json({ email, code: forgotFirst.json.devOtp }));
      check('kode reset tidak bisa untuk verifikasi', cross.status === 400 || forgotFirst.json.devOtp === reg.json.devOtp);
      const verify = await request(baseUrl, '/auth/verify-otp', json({ email, code: reg.json.devOtp }));
      const newAuth = { Authorization: `Bearer ${verify.json.accessToken}` };
      const me = await request(baseUrl, '/me', { headers: newAuth });
      check('akun baru mulai dari nol', me.json.streakDays === 0 && me.json.monthlySaved === 0 && me.json.badgeCount === 0);

      const block = (accountStatus: string) => patch(`/admin/users/${me.json.id}/status`, modAuth, { accountStatus });
      await block('BLOCKED');
      check('akun diblokir langsung kehilangan akses', (await statusOf('/me', newAuth)) === 401);
      await block('ACTIVE');
      check('akun aktif lagi bisa dipakai', (await statusOf('/me', newAuth)) === 200);
      await query('DELETE FROM admin_audit_logs WHERE entity_id = $1', [me.json.id]);

      const menuId = home.json.recommendedMenus[0].id;
      const assigned = await request(baseUrl, '/meal-plans/slots', {
        ...json({ date: toIsoDate(new Date()), mealSlot: 'SIANG', menuId }),
        headers: newAuth,
      });
      check('susun rencana sendiri', assigned.json.mealPlan.days[0].date === toIsoDate(new Date()) && assigned.json.mealPlan.days[0].lunch.menuId === menuId);

      const taken = await request(baseUrl, '/me/profile', { method: 'PATCH', headers: newAuth, body: JSON.stringify({ email: 'raka@email.com' }) });
      check('email milik akun lain ditolak', taken.status === 409);
      const privateDraft = await request(baseUrl, `/recipes/${draftId}/recooks`, { ...json({ caption: 'tanpa foto' }), headers: newAuth });
      check('recook tanpa foto ditolak', privateDraft.status === 400);

      const reset = await request(baseUrl, '/auth/reset-password', json({ email, code: forgotFirst.json.devOtp, newPassword: 'baru12345' }));
      const oldLogin = await request(baseUrl, '/auth/login', json({ email, password: 'awal12345' }));
      const newLogin = await request(baseUrl, '/auth/login', json({ email, password: 'baru12345' }));
      check('reset kata sandi', reset.status === 200 && oldLogin.status === 401 && newLogin.status === 200);

      for (let i = 0; i < 5; i++) await request(baseUrl, '/auth/reset-password', json({ email, code: 'xxxx', newPassword: 'tebak12345' }));
      const locked = await request(baseUrl, '/auth/reset-password', json({ email, code: 'xxxx', newPassword: 'tebak12345' }));
      check('tebakan kode dibatasi', locked.status === 429);
    } finally {
      await query('DELETE FROM users WHERE email = $1', [email]);
      await query('DELETE FROM otp_codes WHERE email = $1', [email]);
    }

    // Cleanup synthetic recipe & audit/notification rows
    await query('DELETE FROM notifications WHERE ref_id = $1', [draftId]);
    await query('DELETE FROM admin_audit_logs WHERE entity_id = $1', [draftId]);
    await query('DELETE FROM recipes WHERE id = $1', [draftId]);

    console.log(`\nALL ${passed} SMOKE TESTS PASSED!`);
  } finally {
    server.close();
    await closePool();
  }
}

run().catch((err) => {
  console.error(err);
  process.exit(1);
});
