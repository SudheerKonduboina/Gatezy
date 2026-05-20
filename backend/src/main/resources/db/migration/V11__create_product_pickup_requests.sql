CREATE TABLE product_pickup_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID NOT NULL REFERENCES orders(id),
    platform_name VARCHAR(100),
    tracking_id VARCHAR(200),
    otp_code VARCHAR(10),
    otp_verified BOOLEAN DEFAULT FALSE,
    pickup_location_label VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pickup_requests_order ON product_pickup_requests(order_id);
