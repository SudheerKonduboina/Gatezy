CREATE TABLE delivery_partner_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    is_online BOOLEAN NOT NULL DEFAULT FALSE,
    is_approved BOOLEAN NOT NULL DEFAULT FALSE,
    wallet_balance DECIMAL(10,2) DEFAULT 0.00,
    total_deliveries INT DEFAULT 0,
    rating_average DECIMAL(3,2) DEFAULT 0.00,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_delivery_profiles_user ON delivery_partner_profiles(user_id);
CREATE INDEX idx_delivery_profiles_online ON delivery_partner_profiles(is_online);

CREATE TABLE delivery_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID NOT NULL UNIQUE REFERENCES orders(id),
    partner_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(30) NOT NULL DEFAULT 'ASSIGNED',
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    picked_at TIMESTAMPTZ,
    delivered_at TIMESTAMPTZ,
    distance_km DECIMAL(6,2),
    earnings_amount DECIMAL(10,2)
);

CREATE INDEX idx_delivery_assignments_order ON delivery_assignments(order_id);
CREATE INDEX idx_delivery_assignments_partner ON delivery_assignments(partner_id);
CREATE INDEX idx_delivery_assignments_status ON delivery_assignments(status);
