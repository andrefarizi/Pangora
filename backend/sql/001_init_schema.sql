-- Pangora PostgreSQL Schema (Compatible with PostgreSQL 16-18 without PostGIS)
-- Note: For cloud deployment with PostGIS, you can additionally add a geography(Point,4326)
-- column on warungs and replace pangora_distance_meters with ST_Distance/ST_DWithin.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Haversine distance in meters between two WGS84 lat/lng coordinates
CREATE OR REPLACE FUNCTION pangora_distance_meters(
    lat1 DOUBLE PRECISION,
    lng1 DOUBLE PRECISION,
    lat2 DOUBLE PRECISION,
    lng2 DOUBLE PRECISION
) RETURNS INTEGER AS $$
DECLARE
    r CONSTANT DOUBLE PRECISION := 6371000.0;
    dlat DOUBLE PRECISION := RADIANS(lat2 - lat1);
    dlng DOUBLE PRECISION := RADIANS(lng2 - lng1);
    a DOUBLE PRECISION;
    c DOUBLE PRECISION;
BEGIN
    a := SIN(dlat / 2) * SIN(dlat / 2) +
         COS(RADIANS(lat1)) * COS(RADIANS(lat2)) *
         SIN(dlng / 2) * SIN(dlng / 2);
    c := 2 * ATAN2(SQRT(a), SQRT(1 - a));
    RETURN ROUND(r * c)::INTEGER;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

CREATE TABLE IF NOT EXISTS schema_migrations (
    version TEXT PRIMARY KEY,
    applied_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    phone TEXT NOT NULL DEFAULT '',
    handle TEXT NOT NULL DEFAULT '',
    bio TEXT NOT NULL DEFAULT '',
    avatar_url TEXT,
    role TEXT NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','CREATOR','MODERATOR','DATA_ADMIN','SUPER_ADMIN')),
    account_status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (account_status IN ('ACTIVE','WARNED','BLOCKED')),
    is_creator BOOLEAN NOT NULL DEFAULT FALSE,
    onboarding_completed BOOLEAN NOT NULL DEFAULT FALSE,
    streak_days INTEGER NOT NULL DEFAULT 0,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS otp_codes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email TEXT NOT NULL,
    code_hash TEXT NOT NULL,
    purpose TEXT NOT NULL DEFAULT 'VERIFY_EMAIL',
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_otp_codes_email ON otp_codes(email, created_at DESC);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash TEXT NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user ON refresh_tokens(user_id);

CREATE TABLE IF NOT EXISTS user_preferences (
    user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    profile_type TEXT NOT NULL DEFAULT 'ANAK_KOS' CHECK (profile_type IN ('ANAK_KOS','KELUARGA')),
    living_place TEXT NOT NULL DEFAULT 'Kos / asrama',
    restrictions JSONB NOT NULL DEFAULT '["Halal"]'::jsonb,
    allergies JSONB NOT NULL DEFAULT '[]'::jsonb,
    spice_level TEXT NOT NULL DEFAULT 'Sedang',
    reminders_master_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    reminder_schedule JSONB NOT NULL DEFAULT '[]'::jsonb,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_locations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    label TEXT NOT NULL,
    address_detail TEXT NOT NULL,
    area_tag TEXT NOT NULL DEFAULT 'Sekitar Kampus USU',
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_user_locations_user ON user_locations(user_id);

CREATE TABLE IF NOT EXISTS budget_configs (
    user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    is_monthly BOOLEAN NOT NULL DEFAULT FALSE,
    daily_budget_idr INTEGER NOT NULL DEFAULT 25000,
    monthly_budget_idr INTEGER NOT NULL DEFAULT 750000,
    breakfast_percent INTEGER NOT NULL DEFAULT 30,
    lunch_percent INTEGER NOT NULL DEFAULT 40,
    dinner_percent INTEGER NOT NULL DEFAULT 30,
    end_of_month_mode BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS expense_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    spent_date DATE NOT NULL DEFAULT CURRENT_DATE,
    meal_slot TEXT NOT NULL CHECK (meal_slot IN ('SARAPAN','SIANG','MALAM','CAMILAN')),
    source_type TEXT NOT NULL CHECK (source_type IN ('BELI_JADI','MASAK_SENDIRI')),
    item_title TEXT NOT NULL,
    amount_idr INTEGER NOT NULL CHECK (amount_idr >= 0),
    calories INTEGER NOT NULL DEFAULT 400,
    protein_g INTEGER NOT NULL DEFAULT 18,
    carbs_g INTEGER NOT NULL DEFAULT 48,
    fat_g INTEGER NOT NULL DEFAULT 12,
    note TEXT NOT NULL DEFAULT '',
    drawable_key TEXT NOT NULL DEFAULT 'img_menu_nasi_ayam_bakar_kangkung',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_expense_logs_user_date ON expense_logs(user_id, spent_date DESC);

CREATE TABLE IF NOT EXISTS warungs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug TEXT UNIQUE NOT NULL,
    name TEXT NOT NULL,
    address TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    area_tag TEXT NOT NULL DEFAULT 'Pintu 1 USU',
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    open_time TEXT NOT NULL DEFAULT '07.00',
    close_time TEXT NOT NULL DEFAULT '21.00',
    hours_json JSONB NOT NULL DEFAULT '[]'::jsonb,
    categories TEXT NOT NULL DEFAULT 'Nasi · Lauk',
    price_range TEXT NOT NULL DEFAULT 'Rp8–15rb',
    lowest_price_idr INTEGER NOT NULL DEFAULT 10000,
    accepts_qris BOOLEAN NOT NULL DEFAULT TRUE,
    is_halal BOOLEAN NOT NULL DEFAULT TRUE,
    is_open BOOLEAN NOT NULL DEFAULT TRUE,
    rating_avg NUMERIC(3,2) NOT NULL DEFAULT 4.70,
    review_count INTEGER NOT NULL DEFAULT 0,
    verification_status TEXT NOT NULL DEFAULT 'VERIFIED' CHECK (verification_status IN ('PENDING','VERIFIED')),
    drawable_key TEXT NOT NULL DEFAULT 'img_warung_bu_sri',
    photo_url TEXT,
    map_x_fraction REAL NOT NULL DEFAULT 0.5,
    map_y_fraction REAL NOT NULL DEFAULT 0.5,
    last_price_survey_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_warungs_coords ON warungs(latitude, longitude);

CREATE TABLE IF NOT EXISTS ingredients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT UNIQUE NOT NULL,
    category TEXT NOT NULL CHECK (category IN ('SAYUR','LAUK','BUMBU','POKOK','BUAH')),
    default_unit TEXT NOT NULL DEFAULT '100g',
    avg_price_idr INTEGER NOT NULL DEFAULT 3000,
    calories_per_100g INTEGER NOT NULL DEFAULT 100,
    protein_per_100g REAL NOT NULL DEFAULT 5.0,
    carbs_per_100g REAL NOT NULL DEFAULT 10.0,
    fat_per_100g REAL NOT NULL DEFAULT 3.0,
    tkpi_code TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS recipes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug TEXT UNIQUE NOT NULL,
    author_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    short_story TEXT NOT NULL DEFAULT '',
    cover_photo_url TEXT,
    drawable_key TEXT NOT NULL DEFAULT 'img_menu_tumis_bayam_tempe_telur',
    category TEXT NOT NULL DEFAULT 'Hemat',
    difficulty TEXT NOT NULL DEFAULT 'Mudah',
    servings INTEGER NOT NULL DEFAULT 2,
    cook_time_minutes INTEGER NOT NULL DEFAULT 20,
    cook_tool TEXT NOT NULL DEFAULT 'STOVE' CHECK (cook_tool IN ('STOVE','RICE_COOKER','NO_COOK')),
    estimated_cost_per_serving INTEGER NOT NULL DEFAULT 6000,
    savings_vs_buy INTEGER NOT NULL DEFAULT 6000,
    calories_per_serving INTEGER NOT NULL DEFAULT 420,
    protein_per_serving REAL NOT NULL DEFAULT 20.0,
    carbs_per_serving REAL NOT NULL DEFAULT 48.0,
    fat_per_serving REAL NOT NULL DEFAULT 12.0,
    is_public BOOLEAN NOT NULL DEFAULT TRUE,
    status TEXT NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','IN_REVIEW','PUBLISHED','REJECTED')),
    rejection_reason TEXT,
    views_count INTEGER NOT NULL DEFAULT 0,
    saves_count INTEGER NOT NULL DEFAULT 0,
    rating_avg NUMERIC(3,2) NOT NULL DEFAULT 4.80,
    review_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_recipes_status ON recipes(status, created_at DESC);

CREATE TABLE IF NOT EXISTS warung_menus (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug TEXT UNIQUE NOT NULL,
    warung_id UUID NOT NULL REFERENCES warungs(id) ON DELETE CASCADE,
    linked_recipe_id UUID REFERENCES recipes(id) ON DELETE SET NULL,
    name TEXT NOT NULL,
    price_idr INTEGER NOT NULL,
    cook_cost_idr INTEGER NOT NULL DEFAULT 7000,
    category TEXT NOT NULL DEFAULT 'Hemat',
    calories_kcal INTEGER NOT NULL DEFAULT 420,
    protein_g REAL NOT NULL DEFAULT 18.0,
    carbs_g REAL NOT NULL DEFAULT 50.0,
    fat_g REAL NOT NULL DEFAULT 12.0,
    fiber_g REAL NOT NULL DEFAULT 6.0,
    prep_minutes INTEGER NOT NULL DEFAULT 20,
    badge_label TEXT NOT NULL DEFAULT 'Sesuai budget',
    is_hemat BOOLEAN NOT NULL DEFAULT FALSE,
    tags JSONB NOT NULL DEFAULT '[]'::jsonb,
    rating_avg NUMERIC(3,2) NOT NULL DEFAULT 4.70,
    review_count INTEGER NOT NULL DEFAULT 0,
    drawable_key TEXT NOT NULL DEFAULT 'img_menu_nasi_ayam_bakar_kangkung',
    photo_url TEXT,
    price_updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_warung_menus_warung ON warung_menus(warung_id);
CREATE INDEX IF NOT EXISTS idx_warung_menus_price ON warung_menus(price_idr);

CREATE TABLE IF NOT EXISTS recipe_ingredient_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS recipe_ingredients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id UUID REFERENCES recipe_ingredient_groups(id) ON DELETE CASCADE,
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    ingredient_id UUID REFERENCES ingredients(id) ON DELETE SET NULL,
    name TEXT NOT NULL,
    amount_label TEXT NOT NULL DEFAULT 'secukupnya',
    estimated_price_idr INTEGER NOT NULL DEFAULT 2000,
    sort_order INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_recipe_ingredients_recipe ON recipe_ingredients(recipe_id);

CREATE TABLE IF NOT EXISTS recipe_steps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    step_number INTEGER NOT NULL,
    instruction TEXT NOT NULL,
    prep_summary TEXT NOT NULL DEFAULT '',
    timer_label TEXT NOT NULL DEFAULT 'Timer memasak',
    duration_seconds INTEGER NOT NULL DEFAULT 180,
    photo_url TEXT
);

CREATE TABLE IF NOT EXISTS reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    menu_id UUID REFERENCES warung_menus(id) ON DELETE CASCADE,
    warung_id UUID REFERENCES warungs(id) ON DELETE CASCADE,
    rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT NOT NULL,
    tags JSONB NOT NULL DEFAULT '[]'::jsonb,
    photo_url TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS recooks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    caption TEXT NOT NULL DEFAULT '',
    rating INTEGER NOT NULL DEFAULT 5 CHECK (rating BETWEEN 1 AND 5),
    photo_url TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS comments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    parent_comment_id UUID REFERENCES comments(id) ON DELETE CASCADE,
    body TEXT NOT NULL,
    likes_count INTEGER NOT NULL DEFAULT 0,
    is_hidden BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_comments_recipe ON comments(recipe_id, created_at DESC);

CREATE TABLE IF NOT EXISTS comment_likes (
    comment_id UUID NOT NULL REFERENCES comments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    PRIMARY KEY (comment_id, user_id)
);

CREATE TABLE IF NOT EXISTS user_follows (
    follower_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    creator_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (follower_id, creator_id)
);

CREATE TABLE IF NOT EXISTS direct_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sender_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    recipient_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    body TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS collections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    color_hex TEXT NOT NULL DEFAULT '#D6F2E9',
    drawable_key TEXT NOT NULL DEFAULT 'img_cari_under10k',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS collection_items (
    collection_id UUID NOT NULL REFERENCES collections(id) ON DELETE CASCADE,
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (collection_id, recipe_id)
);

CREATE TABLE IF NOT EXISTS user_favorites (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_type TEXT NOT NULL CHECK (target_type IN ('MENU','RECIPE','WARUNG')),
    target_id TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, target_type, target_id)
);

CREATE TABLE IF NOT EXISTS meal_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title TEXT NOT NULL DEFAULT 'Rencana Makan Hemat',
    days_count INTEGER NOT NULL DEFAULT 7,
    daily_budget_idr INTEGER NOT NULL DEFAULT 25000,
    total_estimated_idr INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS meal_plan_slots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    meal_plan_id UUID NOT NULL REFERENCES meal_plans(id) ON DELETE CASCADE,
    day_index INTEGER NOT NULL,
    day_short TEXT NOT NULL,
    date_number TEXT NOT NULL,
    full_date_label TEXT NOT NULL,
    meal_slot TEXT NOT NULL CHECK (meal_slot IN ('SARAPAN','SIANG','MALAM','CAMILAN')),
    menu_id UUID REFERENCES warung_menus(id) ON DELETE SET NULL,
    recipe_id UUID REFERENCES recipes(id) ON DELETE SET NULL,
    title TEXT NOT NULL,
    price_idr INTEGER NOT NULL DEFAULT 0,
    calories INTEGER NOT NULL DEFAULT 400,
    is_done BOOLEAN NOT NULL DEFAULT FALSE,
    drawable_key TEXT NOT NULL DEFAULT 'img_menu_bubur_ayam'
);
CREATE INDEX IF NOT EXISTS idx_meal_plan_slots_plan ON meal_plan_slots(meal_plan_id, day_index);

CREATE TABLE IF NOT EXISTS shopping_list_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    meal_plan_id UUID NOT NULL REFERENCES meal_plans(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    qty_label TEXT NOT NULL,
    estimated_price_idr INTEGER NOT NULL DEFAULT 0,
    category TEXT NOT NULL DEFAULT 'Bahan utama',
    is_checked BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS badges (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code TEXT UNIQUE NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    target_value INTEGER NOT NULL DEFAULT 1,
    drawable_key TEXT NOT NULL DEFAULT 'img_ilustrasi_uang'
);

CREATE TABLE IF NOT EXISTS user_badges (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    badge_id UUID NOT NULL REFERENCES badges(id) ON DELETE CASCADE,
    progress_value INTEGER NOT NULL DEFAULT 0,
    unlocked BOOLEAN NOT NULL DEFAULT FALSE,
    unlocked_at TIMESTAMPTZ,
    PRIMARY KEY (user_id, badge_id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    group_label TEXT NOT NULL DEFAULT 'Hari ini',
    type TEXT NOT NULL DEFAULT 'system',
    title TEXT NOT NULL,
    body TEXT NOT NULL,
    is_unread BOOLEAN NOT NULL DEFAULT TRUE,
    ref_id TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications(user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS help_articles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    topic TEXT NOT NULL,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS support_tickets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    user_email TEXT NOT NULL,
    subject TEXT NOT NULL,
    message TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','IN_PROGRESS','RESOLVED')),
    admin_reply TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS moderation_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id UUID REFERENCES users(id) ON DELETE SET NULL,
    target_type TEXT NOT NULL CHECK (target_type IN ('COMMENT','RECOOK','REVIEW')),
    target_id TEXT NOT NULL,
    target_preview TEXT NOT NULL DEFAULT '',
    reason TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','RESOLVED','DISMISSED')),
    resolution_note TEXT,
    resolved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS warung_proposals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    submitted_by UUID REFERENCES users(id) ON DELETE SET NULL,
    warung_name TEXT NOT NULL,
    address TEXT NOT NULL,
    area_tag TEXT NOT NULL DEFAULT 'Sekitar USU',
    menu_sample TEXT NOT NULL DEFAULT '',
    suggested_price_idr INTEGER NOT NULL DEFAULT 12000,
    latitude DOUBLE PRECISION NOT NULL DEFAULT 3.5621,
    longitude DOUBLE PRECISION NOT NULL DEFAULT 98.6565,
    status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED')),
    review_note TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS home_banners (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    subtitle TEXT NOT NULL,
    cta_label TEXT NOT NULL DEFAULT 'Lihat',
    target_route TEXT NOT NULL DEFAULT 'user/recipes',
    bg_color_hex TEXT NOT NULL DEFAULT '#0A835D',
    image_url TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS weekly_challenges (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    target_days INTEGER NOT NULL DEFAULT 7,
    budget_cap_idr INTEGER NOT NULL DEFAULT 150000,
    reward_badge_code TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    start_date DATE NOT NULL DEFAULT CURRENT_DATE,
    end_date DATE NOT NULL DEFAULT (CURRENT_DATE + 7),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS broadcast_notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sent_by UUID REFERENCES users(id) ON DELETE SET NULL,
    target_role TEXT NOT NULL DEFAULT 'ALL',
    title TEXT NOT NULL,
    body TEXT NOT NULL,
    recipient_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS app_settings (
    key TEXT PRIMARY KEY,
    value_json JSONB NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS admin_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    admin_id UUID REFERENCES users(id) ON DELETE SET NULL,
    admin_name TEXT NOT NULL DEFAULT 'System',
    action TEXT NOT NULL,
    entity_type TEXT NOT NULL,
    entity_id TEXT,
    details JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_audit_logs_created ON admin_audit_logs(created_at DESC);
