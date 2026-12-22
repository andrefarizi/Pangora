import assert from 'assert';
import http from 'http';
import { app } from '../app';
import { closePool, query } from '../db/pool';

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

    const expDel = await request(baseUrl, `/expenses/${expId}`, { method: 'DELETE', headers: userAuth });
    check('expense delete cleanup', expDel.status === 200);

    // 6. Scan Detect & Match Formula
    const scan = await request(baseUrl, '/scan/detect', {
      method: 'POST',
      body: JSON.stringify({ hints: ['Telur ayam', 'Tempe', 'Bayam'] }),
    });
    check('scan detect fallback', scan.status === 200 && scan.json.ingredients.length >= 3);

    const match = await request(baseUrl, '/scan/match-recipes', {
      method: 'POST',
      headers: userAuth,
      body: JSON.stringify({ ingredients: ['Telur ayam', 'Tempe', 'Bayam'], remainingDailyBudget: 10000 }),
    });
    check('scan match formula', match.status === 200 && match.json.recipes[0].matchScore > 0);

    // 7. Meal Plan active + Shopping toggle
    const plan = await request(baseUrl, '/meal-plans/active', { headers: userAuth });
    check('meal plan active', plan.status === 200 && plan.json.mealPlan.days.length === 7);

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
