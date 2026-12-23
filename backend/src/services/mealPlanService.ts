import { query } from '../db/pool';
import { HttpError } from '../middleware/errorHandler';
import { addDays, dateFromPlanLabel, parseIsoDate, planDayLabels, startOfDay, toIsoDate } from '../utils/dates';

type MealSlot = 'SARAPAN' | 'SIANG' | 'MALAM';

/** Kata pada nama/tag menu yang menandakan menu melanggar alergi atau pantangan pengguna. */
const AVOID_WORDS: Record<string, string[]> = {
  udang: ['udang', 'seafood'],
  seafood: ['udang', 'ikan', 'cumi', 'seafood', 'lele'],
  'tanpa seafood': ['udang', 'ikan', 'cumi', 'seafood', 'lele'],
  kacang: ['kacang', 'gado', 'pecel', 'sate'],
  telur: ['telur'],
  susu: ['susu', 'keju'],
  gluten: ['mie', 'roti', 'gandum'],
  'tanpa santan': ['santan', 'rendang', 'gulai', 'opor'],
  vegetarian: ['ayam', 'daging', 'sapi', 'ikan', 'udang', 'cumi', 'rendang', 'lele', 'soto'],
  vegan: ['ayam', 'daging', 'sapi', 'ikan', 'udang', 'cumi', 'rendang', 'lele', 'soto', 'telur', 'susu', 'keju'],
};

interface PlanParams {
  userId: string;
  daysCount: number;
  dailyBudgetIdr: number;
  usePantry: boolean;
  pantryItems?: string[];
  avoidRepeats?: boolean;
}

interface PlannedSlot {
  dayIndex: number;
  date: string;
  dayShort: string;
  dateNumber: string;
  fullDateLabel: string;
  mealSlot: MealSlot;
  menuId: string;
  title: string;
  priceIdr: number;
  calories: number;
  drawableKey: string;
}

async function loadAllowedMenus(userId: string): Promise<any[]> {
  const prefsRes = await query<any>('SELECT restrictions, allergies FROM user_preferences WHERE user_id = $1', [userId]);
  const rules: string[] = [...(prefsRes.rows[0]?.restrictions || []), ...(prefsRes.rows[0]?.allergies || [])];
  const avoid = rules.flatMap((rule) => AVOID_WORDS[String(rule).trim().toLowerCase()] || []);

  const menusRes = await query<any>(
    `SELECT id, name, price_idr, category, calories_kcal, drawable_key, tags
     FROM warung_menus
     ORDER BY price_idr ASC`
  );
  return menusRes.rows.filter((m) => {
    const hay = `${m.name} ${(m.tags || []).join(' ')}`.toLowerCase();
    return !avoid.some((word) => hay.includes(word));
  });
}

/** Menyusun rencana tanpa menyimpannya, supaya pratinjau sama persis dengan yang diterapkan. */
export async function buildMealPlan(params: PlanParams) {
  const days = Math.min(14, Math.max(3, params.daysCount));
  const menus = await loadAllowedMenus(params.userId);
  if (menus.length === 0) {
    throw new HttpError(422, 'Belum ada menu yang cocok dengan pantangan dan alergimu.');
  }
  const cheapest = Number(menus[0].price_idr);
  const budget = params.dailyBudgetIdr;

  const recentMenuIds: string[] = [];
  // Memilih menu yang muat di sisa budget; kalau tidak ada yang muat, pakai menu termurah.
  const pick = (cap: number, offset: number, preferred?: (m: any) => boolean) => {
    let pool = menus.filter((m) => Number(m.price_idr) <= cap);
    if (pool.length === 0) pool = menus.filter((m) => Number(m.price_idr) === cheapest);
    if (preferred) {
      const matching = pool.filter(preferred);
      if (matching.length > 0) pool = matching;
    }
    if (params.avoidRepeats !== false) {
      const fresh = pool.filter((m) => !recentMenuIds.slice(-6).includes(m.id));
      if (fresh.length > 0) pool = fresh;
    }
    const picked = pool[offset % pool.length];
    recentMenuIds.push(picked.id);
    return picked;
  };

  const today = new Date();
  const slots: PlannedSlot[] = [];
  let totalEstimated = 0;

  for (let i = 0; i < days; i++) {
    const dt = addDays(today, i + 1);
    const labels = planDayLabels(dt);
    const breakfast = pick(
      Math.min(budget * 0.4, budget - 2 * cheapest),
      i,
      (m) => m.category === 'Sarapan' || Number(m.price_idr) <= 9500
    );
    const lunch = pick(Math.min(budget * 0.6, budget - Number(breakfast.price_idr) - cheapest), i + 1);
    const dinner = pick(budget - Number(breakfast.price_idr) - Number(lunch.price_idr), i + 2);

    for (const [mealSlot, m] of [
      ['SARAPAN', breakfast],
      ['SIANG', lunch],
      ['MALAM', dinner],
    ] as const) {
      totalEstimated += Number(m.price_idr);
      slots.push({
        dayIndex: i,
        date: toIsoDate(dt),
        ...labels,
        mealSlot,
        menuId: m.id,
        title: m.name,
        priceIdr: Number(m.price_idr),
        calories: Number(m.calories_kcal || 0),
        drawableKey: m.drawable_key || 'img_menu_bubur_ayam',
      });
    }
  }

  return { days, slots, totalEstimated, shopping: buildShoppingList(days, params) };
}

function buildShoppingList(days: number, params: PlanParams) {
  const pantryLower = (params.pantryItems || []).map((p) => p.trim().toLowerCase()).filter(Boolean);
  const scale = Math.max(1, Math.round(days / 3));
  const half = Math.max(1, Math.floor(scale / 2));
  const halfUp = Math.max(1, Math.ceil(scale / 2));
  const eggs = Math.min(18, 4 * scale);
  return [
    { name: 'Telur ayam', qty: `${eggs} butir`, price: 2500 * eggs, category: 'Lauk & Protein' },
    { name: 'Tempe', qty: `${scale} papan`, price: 6000 * scale, category: 'Lauk & Protein' },
    { name: 'Dada ayam', qty: `${250 * half} g`, price: 14000 * half, category: 'Lauk & Protein' },
    { name: 'Bayam', qty: `${scale} ikat`, price: 3000 * scale, category: 'Sayur & Buah' },
    { name: 'Kangkung', qty: `${halfUp} ikat`, price: 3000 * halfUp, category: 'Sayur & Buah' },
    { name: 'Wortel & kentang', qty: '500 g', price: 12000, category: 'Sayur & Buah' },
    { name: 'Bawang merah & putih', qty: '200 g', price: 8500, category: 'Bumbu Dapur' },
    { name: 'Kecap manis', qty: '1 botol kecil', price: 9000, category: 'Bumbu Dapur' },
  ].map((item) => ({
    ...item,
    alreadyOwned:
      params.usePantry &&
      pantryLower.some((p) => item.name.toLowerCase().includes(p) || p.includes(item.name.toLowerCase())),
  }));
}

export async function previewMealPlan(params: PlanParams) {
  const plan = await buildMealPlan(params);
  return formatPlan(
    {
      id: '',
      title: `Rencana Otomatis ${plan.days} Hari`,
      days_count: plan.days,
      daily_budget_idr: params.dailyBudgetIdr,
      total_estimated_idr: plan.totalEstimated,
      is_active: false,
      created_at: new Date(),
    },
    plan.slots.map((s) => ({
      id: '',
      day_index: s.dayIndex,
      day_short: s.dayShort,
      date_number: s.dateNumber,
      full_date_label: s.fullDateLabel,
      meal_slot: s.mealSlot,
      menu_id: s.menuId,
      title: s.title,
      price_idr: s.priceIdr,
      calories: s.calories,
      drawable_key: s.drawableKey,
    })),
    plan.shopping.map((it, i) => ({
      id: `preview_${i}`,
      name: it.name,
      qty_label: it.qty,
      estimated_price_idr: it.price,
      category: it.category,
      is_checked: it.alreadyOwned,
    }))
  );
}

export async function generateMealPlan(params: PlanParams) {
  const plan = await buildMealPlan(params);

  await query('UPDATE meal_plans SET is_active = FALSE WHERE user_id = $1', [params.userId]);
  const planRes = await query<{ id: string }>(
    `INSERT INTO meal_plans (user_id, title, days_count, daily_budget_idr, total_estimated_idr, is_active)
     VALUES ($1,$2,$3,$4,$5,true) RETURNING id`,
    [params.userId, `Rencana Otomatis ${plan.days} Hari`, plan.days, params.dailyBudgetIdr, plan.totalEstimated]
  );
  const planId = planRes.rows[0].id;

  for (const s of plan.slots) {
    await query(
      `INSERT INTO meal_plan_slots (meal_plan_id, day_index, day_short, date_number, full_date_label, meal_slot, menu_id, title, price_idr, calories, drawable_key)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11)`,
      [planId, s.dayIndex, s.dayShort, s.dateNumber, s.fullDateLabel, s.mealSlot, s.menuId, s.title, s.priceIdr, s.calories, s.drawableKey]
    );
  }
  for (const item of plan.shopping) {
    await query(
      `INSERT INTO shopping_list_items (meal_plan_id, name, qty_label, estimated_price_idr, category, is_checked)
       VALUES ($1,$2,$3,$4,$5,$6)`,
      [planId, item.name, item.qty, item.price, item.category, item.alreadyOwned]
    );
  }

  return getActiveMealPlan(params.userId);
}

/** Mengisi satu waktu makan pada tanggal tertentu; membuat rencana baru kalau belum ada yang aktif. */
export async function assignMealSlot(params: { userId: string; date: string; mealSlot: MealSlot; menuId: string }) {
  const date = parseIsoDate(params.date);
  if (!date) throw new HttpError(400, 'Tanggal rencana tidak valid.');
  const daysAhead = Math.round((date.getTime() - startOfDay(new Date()).getTime()) / 86_400_000);
  if (Math.abs(daysAhead) > 31) throw new HttpError(400, 'Tanggal rencana terlalu jauh.');

  const menuRes = await query<any>(
    'SELECT id, name, price_idr, calories_kcal, drawable_key FROM warung_menus WHERE id::text = $1',
    [params.menuId]
  );
  if (menuRes.rowCount === 0) throw new HttpError(404, 'Menu tidak ditemukan.');
  const menu = menuRes.rows[0];

  const active = await query<any>(
    'SELECT id FROM meal_plans WHERE user_id = $1 AND is_active = TRUE ORDER BY created_at DESC LIMIT 1',
    [params.userId]
  );
  let planId = active.rows[0]?.id;
  if (!planId) {
    const cfg = await query<any>('SELECT daily_budget_idr FROM budget_configs WHERE user_id = $1', [params.userId]);
    const created = await query<any>(
      `INSERT INTO meal_plans (user_id, title, days_count, daily_budget_idr, total_estimated_idr, is_active)
       VALUES ($1,'Rencana Sendiri',7,$2,0,true) RETURNING id`,
      [params.userId, Number(cfg.rows[0]?.daily_budget_idr ?? 25000)]
    );
    planId = created.rows[0].id;
  }

  const labels = planDayLabels(date);
  const existing = await query<any>(
    'SELECT id FROM meal_plan_slots WHERE meal_plan_id = $1 AND full_date_label = $2 AND meal_slot = $3',
    [planId, labels.fullDateLabel, params.mealSlot]
  );
  const values = [menu.id, menu.name, Number(menu.price_idr), Number(menu.calories_kcal || 0), menu.drawable_key];
  if (existing.rowCount && existing.rowCount > 0) {
    await query(
      `UPDATE meal_plan_slots SET menu_id=$1, title=$2, price_idr=$3, calories=$4, drawable_key=$5, is_done=FALSE
       WHERE id = $6`,
      [...values, existing.rows[0].id]
    );
  } else {
    await query(
      `INSERT INTO meal_plan_slots (menu_id, title, price_idr, calories, drawable_key, meal_plan_id, day_index, day_short, date_number, full_date_label, meal_slot)
       VALUES ($1,$2,$3,$4,$5,$6::uuid,
         COALESCE((SELECT day_index FROM meal_plan_slots WHERE meal_plan_id = $6::uuid AND full_date_label = $9 LIMIT 1),
                  (SELECT COALESCE(MAX(day_index), -1) + 1 FROM meal_plan_slots WHERE meal_plan_id = $6::uuid)),
         $7,$8,$9,$10)`,
      [...values, planId, labels.dayShort, labels.dateNumber, labels.fullDateLabel, params.mealSlot]
    );
  }
  await query(
    `UPDATE meal_plans SET total_estimated_idr =
       (SELECT COALESCE(SUM(price_idr),0) FROM meal_plan_slots WHERE meal_plan_id = $1) WHERE id = $1`,
    [planId]
  );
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

  return formatPlan(plan, slotsRes.rows, shopRes.rows);
}

function formatPlan(plan: any, slotRows: any[], shoppingRows: any[]) {
  // Group slots into days
  const daysMap = new Map<number, any>();
  for (const s of slotRows) {
    if (!daysMap.has(s.day_index)) {
      daysMap.set(s.day_index, {
        id: `${plan.id}_d${s.day_index}`,
        date: toIsoDate(dateFromPlanLabel(s.full_date_label, plan.created_at) || plan.created_at),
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
    days: Array.from(daysMap.values()).sort((a, b) => a.date.localeCompare(b.date)),
    shoppingItems: shoppingRows.map((it) => ({
      id: it.id,
      name: it.name,
      qty: it.qty_label,
      estimatedPrice: Number(it.estimated_price_idr),
      category: it.category,
      isChecked: Boolean(it.is_checked),
    })),
  };
}
