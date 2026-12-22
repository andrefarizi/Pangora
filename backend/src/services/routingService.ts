import { env } from '../config/env';

export interface RouteStep {
  instruction: string;
  distanceMeters: number;
}

export interface RouteResult {
  source: 'osrm' | 'fallback';
  mode: 'walk' | 'motor';
  distanceMeters: number;
  durationMinutes: number;
  polyline: Array<{ lat: number; lng: number }>;
  steps: RouteStep[];
}

export function haversineMeters(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const R = 6371000;
  const toRad = (deg: number) => (deg * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
  return Math.round(R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
}

export async function calculateRoute(params: {
  originLat: number;
  originLng: number;
  destLat: number;
  destLng: number;
  destName: string;
  mode: 'walk' | 'motor';
}): Promise<RouteResult> {
  const profile = params.mode === 'walk' ? 'foot' : 'driving';
  try {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 2500);
    const url = `${env.OSRM_BASE_URL}/route/v1/${profile}/${params.originLng},${params.originLat};${params.destLng},${params.destLat}?overview=full&geometries=geojson&steps=true`;
    const resp = await fetch(url, { signal: controller.signal });
    clearTimeout(timer);
    if (resp.ok) {
      const json: any = await resp.json();
      const route = json?.routes?.[0];
      if (route) {
        const dist = Math.round(Number(route.distance || 0));
        const speedDur =
          params.mode === 'walk'
            ? Math.max(1, Math.round(dist / 75))
            : Math.max(1, Math.round(Number(route.duration || 60) / 60));
        const coords: Array<{ lat: number; lng: number }> = (
          route.geometry?.coordinates || []
        ).map((c: [number, number]) => ({ lat: c[1], lng: c[0] }));
        const rawSteps: any[] = route.legs?.[0]?.steps || [];
        const steps: RouteStep[] = rawSteps.slice(0, 5).map((s) => ({
          instruction: s.name
            ? `Ikuti ${s.name}`
            : s.maneuver?.type === 'arrive'
              ? `${params.destName} ada di tujuan`
              : 'Lanjutkan perjalanan',
          distanceMeters: Math.round(Number(s.distance || 0)),
        }));
        return {
          source: 'osrm',
          mode: params.mode,
          distanceMeters: dist,
          durationMinutes: speedDur,
          polyline: coords.length > 0 ? coords : buildFallbackPolyline(params),
          steps: steps.length > 0 ? steps : buildFallbackSteps(dist, params.destName),
        };
      }
    }
  } catch {
    // Graceful offline fallback
  }

  const straightDist = Math.max(80, Math.round(haversineMeters(params.originLat, params.originLng, params.destLat, params.destLng) * 1.25));
  const durationMinutes =
    params.mode === 'walk'
      ? Math.max(1, Math.round(straightDist / 75))
      : Math.max(1, Math.round(straightDist / 350));

  return {
    source: 'fallback',
    mode: params.mode,
    distanceMeters: straightDist,
    durationMinutes,
    polyline: buildFallbackPolyline(params),
    steps: buildFallbackSteps(straightDist, params.destName),
  };
}

function buildFallbackPolyline(p: { originLat: number; originLng: number; destLat: number; destLng: number }) {
  return [
    { lat: p.originLat, lng: p.originLng },
    { lat: p.originLat, lng: p.destLng },
    { lat: p.destLat, lng: p.destLng },
  ];
}

function buildFallbackSteps(total: number, destName: string): RouteStep[] {
  const s1 = Math.round(total * 0.45);
  const s2 = Math.round(total * 0.4);
  const s3 = Math.max(10, total - s1 - s2);
  return [
    { instruction: 'Keluar ke jalan utama arah kampus', distanceMeters: s1 },
    { instruction: 'Belok mengikuti petunjuk menuju area warung', distanceMeters: s2 },
    { instruction: `${destName} ada di sebelah kanan`, distanceMeters: s3 },
  ];
}
