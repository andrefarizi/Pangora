import { query } from '../db/pool';

export async function logAdminAudit(params: {
  adminId?: string;
  adminName?: string;
  action: string;
  entityType: string;
  entityId?: string;
  details?: Record<string, unknown>;
}): Promise<void> {
  try {
    await query(
      `INSERT INTO admin_audit_logs (admin_id, admin_name, action, entity_type, entity_id, details)
       VALUES ($1,$2,$3,$4,$5,$6::jsonb)`,
      [
        params.adminId || null,
        params.adminName || 'Admin',
        params.action,
        params.entityType,
        params.entityId || null,
        JSON.stringify(params.details || {}),
      ]
    );
  } catch (err) {
    console.warn('[audit] failed to write audit log:', err);
  }
}
