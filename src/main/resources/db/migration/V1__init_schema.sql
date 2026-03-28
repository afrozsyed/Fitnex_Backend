-- ============================================================
-- V1: Initial Schema for Gym Management SaaS
-- ============================================================

-- ============================================================
-- EXTENSIONS
-- ============================================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- ENUMS
-- ============================================================
CREATE TYPE gym_status AS ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING');
CREATE TYPE subscription_status AS ENUM ('ACTIVE', 'EXPIRED', 'CANCELLED', 'TRIAL');
CREATE TYPE user_role AS ENUM ('SUPER_ADMIN', 'GYM_ADMIN', 'TRAINER', 'STAFF');
CREATE TYPE user_status AS ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED');
CREATE TYPE member_status AS ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'EXPIRED');
CREATE TYPE gender AS ENUM ('MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY');
CREATE TYPE billing_cycle AS ENUM ('MONTHLY', 'QUARTERLY', 'HALF_YEARLY', 'YEARLY', 'CUSTOM');
CREATE TYPE membership_status AS ENUM ('ACTIVE', 'EXPIRED', 'CANCELLED', 'PAUSED', 'PENDING');
CREATE TYPE payment_method AS ENUM ('CASH', 'CARD', 'UPI', 'NET_BANKING', 'CHEQUE', 'OTHER');
CREATE TYPE payment_status AS ENUM ('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED', 'PARTIAL');
CREATE TYPE notification_type AS ENUM ('EMAIL', 'SMS', 'PUSH', 'IN_APP');
CREATE TYPE notification_status AS ENUM ('PENDING', 'SENT', 'FAILED', 'READ');
CREATE TYPE audit_action AS ENUM ('CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGOUT', 'ACCESS', 'EXPORT');

-- ============================================================
-- GYMS (Tenant Master Table)
-- ============================================================
CREATE TABLE gyms (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(255) NOT NULL,
    slug            VARCHAR(100) NOT NULL UNIQUE,
    email           VARCHAR(255) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    address         TEXT,
    city            VARCHAR(100),
    state           VARCHAR(100),
    country         VARCHAR(100) DEFAULT 'India',
    pincode         VARCHAR(20),
    logo_url        VARCHAR(500),
    website         VARCHAR(255),
    description     TEXT,
    status          gym_status NOT NULL DEFAULT 'PENDING',
    timezone        VARCHAR(50) DEFAULT 'Asia/Kolkata',
    currency        VARCHAR(10) DEFAULT 'INR',
    max_members     INTEGER DEFAULT 500,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(255)
);

COMMENT ON TABLE gyms IS 'Master tenant table - one row per gym';

-- ============================================================
-- GYM SUBSCRIPTION PLANS (SaaS Plans for gyms)
-- ============================================================
CREATE TABLE gym_subscription_plans (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(100) NOT NULL,
    description     TEXT,
    price           DECIMAL(10,2) NOT NULL,
    billing_cycle   billing_cycle NOT NULL DEFAULT 'MONTHLY',
    max_members     INTEGER NOT NULL DEFAULT 100,
    max_trainers    INTEGER NOT NULL DEFAULT 5,
    features        JSONB,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE gym_subscription_plans IS 'SaaS subscription plans offered to gyms';

-- ============================================================
-- GYM SUBSCRIPTIONS (Which plan a gym is on)
-- ============================================================
CREATE TABLE gym_subscriptions (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    plan_id         UUID NOT NULL REFERENCES gym_subscription_plans(id),
    status          subscription_status NOT NULL DEFAULT 'TRIAL',
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    amount_paid     DECIMAL(10,2) NOT NULL DEFAULT 0,
    payment_reference VARCHAR(255),
    auto_renew      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_gym_subscriptions_gym_id ON gym_subscriptions(gym_id);
CREATE INDEX idx_gym_subscriptions_status ON gym_subscriptions(status);

-- ============================================================
-- ROLES (Global - no gym_id)
-- ============================================================
CREATE TABLE roles (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            user_role NOT NULL UNIQUE,
    description     VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ============================================================
-- USERS
-- ============================================================
CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    role_id         UUID NOT NULL REFERENCES roles(id),
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(255) NOT NULL,
    phone           VARCHAR(20),
    password_hash   VARCHAR(255) NOT NULL,
    status          user_status NOT NULL DEFAULT 'ACTIVE',
    profile_pic_url VARCHAR(500),
    last_login_at   TIMESTAMP WITH TIME ZONE,
    refresh_token   TEXT,
    refresh_token_expiry TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(255),
    UNIQUE (gym_id, email)
);

CREATE INDEX idx_users_gym_id ON users(gym_id);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_gym_email ON users(gym_id, email);

-- ============================================================
-- MEMBERS
-- ============================================================
CREATE TABLE members (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id              UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    first_name          VARCHAR(100) NOT NULL,
    last_name           VARCHAR(100) NOT NULL,
    email               VARCHAR(255),
    phone               VARCHAR(20) NOT NULL,
    date_of_birth       DATE,
    gender              gender,
    address             TEXT,
    emergency_contact_name  VARCHAR(200),
    emergency_contact_phone VARCHAR(20),
    profile_pic_url     VARCHAR(500),
    blood_group         VARCHAR(10),
    medical_notes       TEXT,
    status              member_status NOT NULL DEFAULT 'ACTIVE',
    joined_at           DATE NOT NULL DEFAULT CURRENT_DATE,
    member_code         VARCHAR(50),
    referred_by         UUID REFERENCES members(id),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(255),
    UNIQUE (gym_id, phone),
    UNIQUE (gym_id, member_code)
);

CREATE INDEX idx_members_gym_id ON members(gym_id);
CREATE INDEX idx_members_phone ON members(gym_id, phone);
CREATE INDEX idx_members_status ON members(gym_id, status);
CREATE INDEX idx_members_name ON members(gym_id, first_name, last_name);

-- ============================================================
-- MEMBERSHIP PLANS (Per gym)
-- ============================================================
CREATE TABLE membership_plans (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    duration_days   INTEGER NOT NULL,
    price           DECIMAL(10,2) NOT NULL,
    billing_cycle   billing_cycle NOT NULL DEFAULT 'MONTHLY',
    max_freezes     INTEGER NOT NULL DEFAULT 0,
    features        JSONB,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order      INTEGER DEFAULT 0,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(255)
);

CREATE INDEX idx_membership_plans_gym_id ON membership_plans(gym_id);
CREATE INDEX idx_membership_plans_active ON membership_plans(gym_id, is_active);

-- ============================================================
-- MEMBER SUBSCRIPTIONS
-- ============================================================
CREATE TABLE member_subscriptions (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    member_id       UUID NOT NULL REFERENCES members(id) ON DELETE CASCADE,
    plan_id         UUID NOT NULL REFERENCES membership_plans(id),
    status          membership_status NOT NULL DEFAULT 'ACTIVE',
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    freeze_start    DATE,
    freeze_end      DATE,
    freeze_count    INTEGER NOT NULL DEFAULT 0,
    discount_pct    DECIMAL(5,2) DEFAULT 0,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    net_amount      DECIMAL(10,2) NOT NULL,
    notes           TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(255)
);

CREATE INDEX idx_member_sub_gym_id ON member_subscriptions(gym_id);
CREATE INDEX idx_member_sub_member_id ON member_subscriptions(member_id);
CREATE INDEX idx_member_sub_status ON member_subscriptions(gym_id, status);
CREATE INDEX idx_member_sub_end_date ON member_subscriptions(gym_id, end_date);

-- ============================================================
-- PAYMENTS
-- ============================================================
CREATE TABLE payments (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id              UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    member_id           UUID NOT NULL REFERENCES members(id),
    subscription_id     UUID REFERENCES member_subscriptions(id),
    amount              DECIMAL(10,2) NOT NULL,
    discount_amount     DECIMAL(10,2) DEFAULT 0,
    tax_amount          DECIMAL(10,2) DEFAULT 0,
    net_amount          DECIMAL(10,2) NOT NULL,
    payment_method      payment_method NOT NULL,
    payment_status      payment_status NOT NULL DEFAULT 'PENDING',
    transaction_id      VARCHAR(255),
    reference_number    VARCHAR(255),
    payment_date        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    notes               TEXT,
    receipt_url         VARCHAR(500),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(255)
);

CREATE INDEX idx_payments_gym_id ON payments(gym_id);
CREATE INDEX idx_payments_member_id ON payments(member_id);
CREATE INDEX idx_payments_date ON payments(gym_id, payment_date);
CREATE INDEX idx_payments_status ON payments(gym_id, payment_status);

-- ============================================================
-- ATTENDANCE
-- ============================================================
CREATE TABLE attendance (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    member_id       UUID NOT NULL REFERENCES members(id) ON DELETE CASCADE,
    check_in_time   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    check_out_time  TIMESTAMP WITH TIME ZONE,
    duration_minutes INTEGER,
    notes           TEXT,
    checked_in_by   UUID REFERENCES users(id),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_attendance_gym_id ON attendance(gym_id);
CREATE INDEX idx_attendance_member_id ON attendance(member_id);
CREATE INDEX idx_attendance_date ON attendance(gym_id, check_in_time);

-- ============================================================
-- NOTIFICATIONS
-- ============================================================
CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    title           VARCHAR(500) NOT NULL,
    message         TEXT NOT NULL,
    type            notification_type NOT NULL DEFAULT 'IN_APP',
    target_role     user_role,
    target_member_id UUID REFERENCES members(id),
    is_broadcast    BOOLEAN NOT NULL DEFAULT FALSE,
    scheduled_at    TIMESTAMP WITH TIME ZONE,
    sent_at         TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(255)
);

CREATE INDEX idx_notifications_gym_id ON notifications(gym_id);

-- ============================================================
-- NOTIFICATION LOGS
-- ============================================================
CREATE TABLE notification_logs (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID NOT NULL REFERENCES gyms(id) ON DELETE CASCADE,
    notification_id UUID NOT NULL REFERENCES notifications(id) ON DELETE CASCADE,
    recipient_type  VARCHAR(50) NOT NULL,
    recipient_id    UUID,
    recipient_email VARCHAR(255),
    recipient_phone VARCHAR(20),
    status          notification_status NOT NULL DEFAULT 'PENDING',
    sent_at         TIMESTAMP WITH TIME ZONE,
    error_message   TEXT,
    retry_count     INTEGER NOT NULL DEFAULT 0,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notif_logs_gym_id ON notification_logs(gym_id);
CREATE INDEX idx_notif_logs_notification_id ON notification_logs(notification_id);

-- ============================================================
-- AUDIT LOGS
-- ============================================================
CREATE TABLE audit_logs (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    gym_id          UUID REFERENCES gyms(id),
    user_id         UUID REFERENCES users(id),
    action          audit_action NOT NULL,
    entity_type     VARCHAR(100) NOT NULL,
    entity_id       UUID,
    old_value       JSONB,
    new_value       JSONB,
    ip_address      VARCHAR(50),
    user_agent      TEXT,
    request_id      VARCHAR(100),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_gym_id ON audit_logs(gym_id);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);

-- ============================================================
-- UPDATED_AT Auto-trigger Function
-- ============================================================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply trigger to all tables with updated_at
DO $$
DECLARE
    t TEXT;
BEGIN
    FOREACH t IN ARRAY ARRAY[
        'gyms', 'gym_subscriptions', 'gym_subscription_plans',
        'users', 'members', 'membership_plans', 'member_subscriptions',
        'payments', 'attendance', 'notifications'
    ]
    LOOP
        EXECUTE format(
            'CREATE TRIGGER trg_%s_updated_at
             BEFORE UPDATE ON %s
             FOR EACH ROW EXECUTE FUNCTION update_updated_at_column()',
            replace(t, '_', ''), t
        );
    END LOOP;
END$$;
