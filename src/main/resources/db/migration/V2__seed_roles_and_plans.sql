-- ============================================================
-- V2: Seed Initial Roles and Default SaaS Plans
-- ============================================================

-- Default Roles
INSERT INTO roles (id, name, description) VALUES
    (uuid_generate_v4(), 'SUPER_ADMIN', 'Platform super administrator with full access'),
    (uuid_generate_v4(), 'GYM_ADMIN',  'Gym owner/administrator with full gym access'),
    (uuid_generate_v4(), 'TRAINER',    'Gym trainer with member and attendance access'),
    (uuid_generate_v4(), 'STAFF',      'Front desk staff with limited access')
ON CONFLICT (name) DO NOTHING;

-- Default SaaS Subscription Plans
INSERT INTO gym_subscription_plans (id, name, description, price, billing_cycle, max_members, max_trainers, features, is_active) VALUES
(
    uuid_generate_v4(),
    'Starter',
    'Perfect for small gyms getting started',
    999.00,
    'MONTHLY',
    100,
    3,
    '{"features": ["Member Management", "Attendance Tracking", "Basic Reports"]}',
    TRUE
),
(
    uuid_generate_v4(),
    'Professional',
    'For growing gyms with advanced needs',
    2499.00,
    'MONTHLY',
    500,
    10,
    '{"features": ["All Starter Features", "Payment Tracking", "SMS Notifications", "Advanced Reports", "Revenue Analytics"]}',
    TRUE
),
(
    uuid_generate_v4(),
    'Enterprise',
    'For large gyms and chains',
    5999.00,
    'MONTHLY',
    2000,
    50,
    '{"features": ["All Professional Features", "Multi-location Support", "API Access", "Priority Support", "Custom Reports", "White Label"]}',
    TRUE
)
ON CONFLICT DO NOTHING;
