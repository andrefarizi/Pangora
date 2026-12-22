import { query } from '../db/pool';

export interface MatchedRecipeResult {
  id: string;
  title: string;
  description: string;
  authorId: string;
  authorName: string;
  authorHandle: string;
  durationMinutes: number;
  costPerPortion: number;
  savingsVsBuy: number;
  difficulty: string;
  portions: number;
  rating: number;
  reviewCount: number;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
  drawableKey: string;
  coverPhotoUrl: string | null;
  matchedIngredientsCount: number;
  totalIngredientsCount: number;
  missingIngredients: Array<{ name: string; amount: string; estimatedPrice: number }>;
  missingCostIdr: number;
  matchScore: number;
}

/**
 * Computes recipe match score using exact Pangora Blueprint Section 5.2 formula:
 * Score = 0.65 * (|owned ∩ recipe| / |recipe|) + 0.35 * max(0, 1 - missingCost / remainingDailyBudget)
 */
export async function matchRecipesByIngredients(params: {
  ingredientNames: string[];
  remainingDailyBudget: number;
}): Promise<MatchedRecipeResult[]> {
  const ownedNormalized = params.ingredientNames
    .map((s) => s.trim().toLowerCase())
    .filter(Boolean);
  const budgetDenominator = Math.max(params.remainingDailyBudget, 1);

  const recipesRes = await query<any>(
    `SELECT r.*, u.full_name AS author_name, u.handle AS author_handle
     FROM recipes r
     JOIN users u ON u.id = r.author_id
     WHERE r.status = 'PUBLISHED' AND r.is_public = TRUE`
  );

  const ingsRes = await query<any>(
    `SELECT recipe_id, name, amount_label, estimated_price_idr
     FROM recipe_ingredients
     ORDER BY sort_order ASC`
  );

  const ingByRecipe = new Map<string, any[]>();
  for (const row of ingsRes.rows) {
    const arr = ingByRecipe.get(row.recipe_id) || [];
    arr.push(row);
    ingByRecipe.set(row.recipe_id, arr);
  }

  const results: MatchedRecipeResult[] = recipesRes.rows.map((r) => {
    const recipeIngs = ingByRecipe.get(r.id) || [];
    const total = Math.max(recipeIngs.length, 1);

    let matched = 0;
    const missing: Array<{ name: string; amount: string; estimatedPrice: number }> = [];
    let missingCost = 0;

    for (const ri of recipeIngs) {
      const rName = String(ri.name).toLowerCase();
      const isOwned = ownedNormalized.some((own) => rName.includes(own) || own.includes(rName));
      if (isOwned) {
        matched += 1;
      } else {
        const price = Number(ri.estimated_price_idr || 0);
        missingCost += price;
        missing.push({
          name: ri.name,
          amount: ri.amount_label,
          estimatedPrice: price,
        });
      }
    }

    const overlapRatio = matched / total;
    const budgetRatio = Math.max(0, 1 - missingCost / budgetDenominator);
    const score = Number((0.65 * overlapRatio + 0.35 * budgetRatio).toFixed(4));

    return {
      id: r.id,
      title: r.title,
      description: r.short_story,
      authorId: r.author_id,
      authorName: r.author_name,
      authorHandle: r.author_handle,
      durationMinutes: Number(r.cook_time_minutes),
      costPerPortion: Number(r.estimated_cost_per_serving),
      savingsVsBuy: Number(r.savings_vs_buy),
      difficulty: r.difficulty,
      portions: Number(r.servings),
      rating: Number(r.rating_avg),
      reviewCount: Number(r.review_count),
      calories: Number(r.calories_per_serving),
      proteinG: Math.round(Number(r.protein_per_serving)),
      carbsG: Math.round(Number(r.carbs_per_serving)),
      fatG: Math.round(Number(r.fat_per_serving)),
      drawableKey: r.drawable_key,
      coverPhotoUrl: r.cover_photo_url,
      matchedIngredientsCount: matched,
      totalIngredientsCount: recipeIngs.length,
      missingIngredients: missing,
      missingCostIdr: missingCost,
      matchScore: score,
    };
  });

  return results.sort((a, b) => b.matchScore - a.matchScore);
}
