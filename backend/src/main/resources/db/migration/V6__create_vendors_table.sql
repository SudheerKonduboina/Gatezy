CREATE TABLE vendors (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    university_id UUID NOT NULL REFERENCES universities(id),
    user_id UUID NOT NULL REFERENCES users(id),
    shop_name VARCHAR(200) NOT NULL,
    shop_category VARCHAR(50),
    is_approved BOOLEAN NOT NULL DEFAULT FALSE,
    is_open BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_vendors_university ON vendors(university_id);
CREATE INDEX idx_vendors_user ON vendors(user_id);
CREATE INDEX idx_vendors_approved ON vendors(is_approved);
