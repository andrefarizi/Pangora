import fs from 'fs';
import { env } from '../config/env';
import { query } from '../db/pool';

export interface DetectedIngredient {
  id: string;
  name: string;
  amount: string;
  estimatedPrice: number;
  category: string;
  confidencePercent: number;
  isManual: boolean;
}

interface RawAiIngredient {
  name: string;
  amount?: string;
  confidence?: number;
}

function tokenize(text: string): string[] {
  return text
    .toLowerCase()
    .replace(/[^a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter((t) => t.length >= 3);
}

/**
 * Detects cooking ingredients from an uploaded image (or base64 string).
 * Uses Google Gemini Vision REST API (configured via GEMINI_MODEL, defaulting to
 * gemini-3.5-flash-lite with automatic retry to gemini-flash-latest on HTTP 404).
 * Falls back cleanly to local TKPI ingredients when GEMINI_API_KEY is unset or unreachable.
 */
export async function detectIngredientsFromImage(params: {
  filePath?: string;
  mimeType?: string;
  base64Image?: string;
  hints?: string[];
}): Promise<{ source: 'gemini' | 'fallback'; model: string; ingredients: DetectedIngredient[] }> {
  let rawNames: RawAiIngredient[] = [];
  let source: 'gemini' | 'fallback' = 'fallback';
  let usedModel = env.GEMINI_MODEL;

  if (env.GEMINI_API_KEY) {
    try {
      const b64 =
        params.base64Image ||
        (params.filePath ? fs.readFileSync(params.filePath).toString('base64') : '');
      if (b64) {
        const mime = params.mimeType || 'image/jpeg';
        const body = {
          contents: [
            {
              parts: [
                {
                  text: 'Identifikasi semua bahan masakan mentah Indonesia yang terlihat di foto ini. Kembalikan JSON array of objects dengan properti name (Bahasa Indonesia singkat, misal: "Telur ayam", "Tempe", "Bayam"), amount (estimasi takaran), dan confidence (0-100).',
                },
                {
                  inlineData: {
                    mimeType: mime,
                    data: b64,
                  },
                },
              ],
            },
          ],
          generationConfig: {
            responseMimeType: 'application/json',
            temperature: 0.2,
          },
        };

        const modelsToTry = Array.from(new Set([env.GEMINI_MODEL, 'gemini-flash-latest']));
        for (const model of modelsToTry) {
          const url = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(env.GEMINI_API_KEY)}`;
          const controller = new AbortController();
          const timer = setTimeout(() => controller.abort(), 20_000);
          try {
            const resp = await fetch(url, {
              method: 'POST',
              headers: { 'Content-Type': 'application/json' },
              body: JSON.stringify(body),
              signal: controller.signal,
            });
            clearTimeout(timer);

            if (resp.status === 404) {
              console.warn(`[vision] Model ${model} returned 404, trying fallback model...`);
              continue;
            }
            if (resp.ok) {
              const data: any = await resp.json();
              const text = data?.candidates?.[0]?.content?.parts?.[0]?.text || '[]';
              const parsed = JSON.parse(text);
              if (Array.isArray(parsed) && parsed.length > 0) {
                rawNames = parsed.filter((x: any) => typeof x?.name === 'string');
                source = 'gemini';
                usedModel = model;
                break;
              }
            } else {
              console.warn(`[vision] Gemini ${model} HTTP ${resp.status}`);
            }
          } finally {
            clearTimeout(timer);
          }
        }
      }
    } catch (err) {
      console.warn('[vision] Gemini fallback triggered:', (err as Error).message);
    }
  }

  // Fallback when GEMINI_API_KEY is unset or unreachable
  if (rawNames.length === 0) {
    if (params.hints && params.hints.length > 0) {
      rawNames = params.hints.map((name) => ({ name, amount: '1 porsi', confidence: 94 }));
    } else {
      rawNames = [
        { name: 'Telur ayam', amount: '2 butir', confidence: 98 },
        { name: 'Tempe', amount: '1 papan kecil', confidence: 95 },
        { name: 'Bayam', amount: '1 ikat', confidence: 92 },
      ];
    }
  }

  // Match against PostgreSQL TKPI ingredients table (exact, substring, then keyword token)
  const allIngRes = await query<{
    id: string;
    name: string;
    category: string;
    default_unit: string;
    avg_price_idr: number;
  }>('SELECT id, name, category, default_unit, avg_price_idr FROM ingredients');

  const detected: DetectedIngredient[] = [];
  const seen = new Set<string>();

  for (const raw of rawNames) {
    const q = raw.name.trim().toLowerCase();
    if (!q) continue;
    const qTokens = tokenize(q);

    const match =
      allIngRes.rows.find(
        (dbIng) =>
          dbIng.name.toLowerCase() === q ||
          dbIng.name.toLowerCase().includes(q) ||
          q.includes(dbIng.name.toLowerCase())
      ) ||
      allIngRes.rows.find((dbIng) => {
        const dbTokens = tokenize(dbIng.name);
        return dbTokens.some((dt) => dt.length >= 4 && qTokens.includes(dt));
      });

    const key = match ? match.id : q;
    if (seen.has(key)) continue;
    seen.add(key);

    detected.push({
      id: match?.id || `custom_${q.replace(/\s+/g, '_')}`,
      name: match?.name || raw.name.trim(),
      amount: raw.amount || match?.default_unit || 'secukupnya',
      estimatedPrice: match?.avg_price_idr ?? 3000,
      category: match?.category || 'LAUK',
      confidencePercent: Math.min(100, Math.max(50, Math.round(raw.confidence ?? 90))),
      isManual: false,
    });
  }

  return { source, model: usedModel, ingredients: detected };
}
