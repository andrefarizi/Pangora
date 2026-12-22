import { query } from '../db/pool';

const DAY_NAMES = ['Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab'];
const FULL_DAYS = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
const MONTHS = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];

export async function generateMealPlan(params: {
  userId: string;
  daysCount: number;
  dailyBudgetIdr: number;
  usePantry: boolean;
  pantryItems?: string[];
  avoidRepeats?: boolean;
}) {
  const days = Math.min(14, Math.max(3, params.daysCount));
  const prefsRes = await query<any>('SELECT restrictions, allergies FROM user_preferences WHERE user_id = $1', [params.userId]);
  const allergies: string[] = (prefsRes.rows[0]?.allergies || []).map((x: string) => x.toLowerCase());

  const menusRes = await query<any>(
    `SELECT id, name, price_idr, category, calories_kcal, drawable_key, tags
     FROM warung_menus
     ORDER BY price_idr ASC`
  );

  // Filter allergies crudely by name/tag match
  const safeMenus = menusRes.rows.filter((m) => {
    const hay = `${m.name} ${(m.tags || []).join(' ')}`.toLowerCase();
    return !allergies.some((a) => hay.includes(a));
  });
  const poolMenus = safeMenus.length >= 6 ? safeMenus : menusRes.rows;

  const breakfastPool = poolMenus.filter((m) => m.category === 'Sarapan' || m.price_idr <= 9500);
  const lunchPool = poolMenus.filter((m) => m.price_idr <= Math.max(12000, params.dailyBudgetIdr * 0.5));
  const dinnerPool = poolMenus.filter((m) => m.price_idr <= Math.max(10000, params.dailyBudgetIdr * 0.4));

  const bList = breakfastPool.length > 0 ? breakfastPool : poolMenus;
  const lList = lunchPool.length > 0 ? lunchPool : poolMenus;
  const dList = dinnerPool.length > 0 ? dinnerPool : poolMenus;

  const recentMenuIds: string[] = [];
  const pickMenu = (list: any[], seedOffset: number) => {
    if (params.avoidRepeats !== false) {
      const nonRecent = list.filter((m) => !recentMenuIds.slice(-6).includes(m.id));
      if (nonRecent.length > 0) {
        const picked = nonRecent[seedOffset % nonRecent.length];
        recentMenuIds.push(picked.id);
        return picked;
      }
    }
    const picked = list[seedOffset % list.length];
    recentMenuIds.push(picked.id);
    return picked;
  };

  const today = new Date();
  const slots: Array<{
    dayIndex: number;
    dayShort: string;
    dateNumber: string;
    fullDateLabel: string;
    mealSlot: 'SARAPAN' | 'SIANG' | 'MALAM';
    menuId: string;
    title: string;
    priceIdr: number;
    calories: number;
    drawableKey: string;
  }> = [];

  let totalEstimated = 0;

  for (let i = 0; i < days; i++) {
    const dt = new Date(today.getTime() + (i + 1) * 24 * 60 * 60 * 1000);
    const dayShort = DAY_NAMES[dt.getDay()];
    const dateNumber = String(dt.getDate());
    const fullDateLabel = `${FULL_DAYS[dt.getDay()]}, ${dt.getDate()} ${MONTHS[dt.getMonth()]}`;

    const breakfast = pickMenu(bList, i);
    const lunch = pickMenu(lList, i + 1);
    const dinner = pickMenu(dList, i + 2);

    for (const [slot, m] of [
      ['SARAPAN', breakfast],
      ['SIANG', lunch],
      ['MALAM', dinner],
    ] as const) {
      const price = Number(m.price_idr);
      totalEstimated += price;
      slots.push({
        dayIndex: i,
        dayShort,
        dateNumber,
        fullDateLabel,
        mealSlot: slot,
        menuId: m.id,
        title: m.name,
        priceIdr: price,
        calories: Number(m.calories_kcal || 400),
        drawableKey: m.drawable_key || 'img_menu_bubur_ayam',
      });
    }
  }

  // Deactivate previous active plans and create new one
  await query('UPDATE meal_plans SET is_active = FALSE WHERE user_id = $1', [params.userId]);
  const planRes = await query<{ id: string }>(
    `INSERT INTO meal_plans (user_id, title, days_count, daily_budget_idr, total_estimated_idr, is_active)
     VALUES ($1,$2,$3,$4,$5,true) RETURNING id`,
    [params.userId, `Rencana Otomatis ${days} Hari`, days, params.dailyBudgetIdr, totalEstimated]
  );
  const planId = planRes.rows[0].id;

  for (const s of slots) {
    await query(
      `INSERT INTO meal_plan_slots (meal_plan_id, day_index, day_short, date_number, full_date_label, meal_slot, menu_id, title, price_idr, calories, drawable_key)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11)`,
      [planId, s.dayIndex, s.dayShort, s.dateNumber, s.fullDateLabel, s.mealSlot, s.menuId, s.title, s.priceIdr, s.calories, s.drawableKey]
    );
  }

  // Build aggregated shopping list from TKPI ingredients scaled by days
  const pantryLower = (params.pantryItems || []).map((p) => p.toLowerCase());
  const scale = Math.max(1, Math.round(days / 3));
  const shopSeed = [
    { name: 'Telur ayam', qty: `${Math.min(18, 4 * scale)} butir`, price: 2500 * Math.min(18, 4 * scale), category: 'Lauk & Protein' },
    { name: 'Tempe', qty: `${Math.max(1, scale)} papan`, price: 6000 * Math.max(1, scale), category: 'Lauk & Protein' },
    { name: 'Dada ayam', qty: `${250 * Math.max(1, Math.floor(scale / 2))} g`, price: 14000 * Math.max(1, Math.floor(scale / 2)), category: 'Lauk & Protein' },
    { name: 'Bayam', qty: `${Math.max(1, scale)} ikat`, price: 3000 * Math.max(1, scale), category: 'Sayur & Buah' },
    { name: 'Kangkung', qty: `${Math.max(1, Math.ceil(scale / 2))} ikat`, price: 3000 * Math.max(1, Math.ceil(scale / 2)), category: 'Sayur & Buah' },
    { name: 'Wortel & kentang', qty: '500 g', price: 12000, category: 'Sayur & Buah' },
    { name: 'Bawang merah & putih', qty: '200 g', price: 8500, category: 'Bumbu Dapur' },
    { name: 'Kecap manis', qty: '1 botol kecil', price: 9000, category: 'Bumbu Dapur' },
  ];

  for (const item of shopSeed) {
    const alreadyOwned =
      params.usePantry &&
      pantryLower.some((p) => item.name.toLowerCase().includes(p) || p.includes(item.name.toLowerCase()));
    await query(
      `INSERT INTO shopping_list_items (meal_plan_id, name, qty_label, estimated_price_idr, category, is_checked)
       VALUES ($1,$2,$3,$4,$5,$6)`,
      [planId, item.name, item.qty, item.price, item.category, alreadyOwned]
    );
  }

  return getActiveMealPlan(params.userId);
}

export async function getActiveMealPlan(userId: string) {
  const planRes = await query<any>(
    `SELECT * FROM meal_plans WHERE user_id = $1 AND is_active = TRUE ORDER BY created_at DESC LIMIT 1`,
    [userId]
  );
  if (planRes.rowCount === 0) return null;
  const plan = planRes.rows[0];

  const slotsRes = await query<any>(
    `SELECT * FROM meal_plan_slots WHERE meal_plan_id = $1 ORDER BY day_index ASC, CASE meal_slot WHEN 'SARAPAN' THEN 1 WHEN 'SIANG' THEN 2 ELSE 3 END`,
    [plan.id]
  );
  const shopRes = await query<any>(
    `SELECT * FROM shopping_list_items WHERE meal_plan_id = $1 ORDER BY category ASC, name ASC`,
    [plan.id]
  );

  // Group slots into days
  const daysMap = new Map<number, any>();
  for (const s of slotsRes.rows) {
    if (!daysMap.has(s.day_index)) {
      daysMap.set(s.day_index, {
        id: `${plan.id}_d${s.day_index}`,
        dayIndex: s.day_index,
        dayShort: s.day_short,
        dateNumber: s.date_number,
        fullDateLabel: s.full_date_label,
        breakfast: null,
        lunch: null,
        dinner: null,
      });
    }
    const d = daysMap.get(s.day_index);
    const mealObj = {
      slotId: s.id,
      menuId: s.menu_id || '',
      title: s.title,
      price: Number(s.price_idr),
      calories: Number(s.calories),
      isDone: Boolean(s.is_done),
      drawableKey: s.drawable_key,
    };
    if (s.meal_slot === 'SARAPAN') d.breakfast = mealObj;
    else if (s.meal_slot === 'SIANG') d.lunch = mealObj;
    else if (s.meal_slot === 'MALAM') d.dinner = mealObj;
  }

  return {
    id: plan.id,
    title: plan.title,
    daysCount: Number(plan.days_count),
    dailyBudgetIdr: Number(plan.daily_budget_idr),
    totalEstimatedIdr: Number(plan.total_estimated_idr),
    isActive: Boolean(plan.is_active),
    days: Array.from(daysMap.values()),
    shoppingItems: shopRes.rows.map((it) => ({
      id: it.id,
      name: it.name,
      qty: it.qty_label,
      estimatedPrice: Number(it.estimated_price_idr),
      category: it.category,
      isChecked: Boolean(it.is_checked),
    })),
  };
}
