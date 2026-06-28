-- Prata 925 core schema

CREATE TABLE suppliers (
    id UUID PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    api_base_url VARCHAR(512),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE supplier_sync_runs (
    id UUID PRIMARY KEY,
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    status VARCHAR(32) NOT NULL,
    products_synced INTEGER NOT NULL DEFAULT 0,
    message TEXT,
    started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    finished_at TIMESTAMPTZ
);

CREATE TABLE collections (
    id UUID PRIMARY KEY,
    slug VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    image_url VARCHAR(1024),
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE products (
    id UUID PRIMARY KEY,
    supplier_id UUID REFERENCES suppliers(id),
    supplier_sku VARCHAR(128),
    slug VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(512) NOT NULL,
    description TEXT,
    cost_cents BIGINT NOT NULL DEFAULT 0,
    price_cents BIGINT NOT NULL,
    certification_925 BOOLEAN NOT NULL DEFAULT TRUE,
    stock INTEGER NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    search_vector TSVECTOR,
    deleted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX products_search_idx ON products USING GIN(search_vector);
CREATE INDEX products_active_idx ON products(active) WHERE deleted_at IS NULL;

CREATE TABLE product_variants (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products(id),
    sku VARCHAR(128) NOT NULL UNIQUE,
    label VARCHAR(255),
    price_cents BIGINT,
    stock INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE product_images (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products(id),
    url VARCHAR(1024) NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE collection_products (
    collection_id UUID NOT NULL REFERENCES collections(id),
    product_id UUID NOT NULL REFERENCES products(id),
    PRIMARY KEY (collection_id, product_id)
);

CREATE TABLE price_rules (
    id UUID PRIMARY KEY,
    supplier_id UUID REFERENCES suppliers(id),
    markup_percent NUMERIC(8,2) NOT NULL DEFAULT 200.00,
    min_price_cents BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE customers (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(255),
    role VARCHAR(32) NOT NULL DEFAULT 'CUSTOMER',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    refresh_token_hash VARCHAR(255),
    refresh_token_expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE addresses (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id),
    label VARCHAR(64),
    street VARCHAR(255) NOT NULL,
    number VARCHAR(32) NOT NULL,
    complement VARCHAR(255),
    neighborhood VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    state VARCHAR(8) NOT NULL,
    zip_code VARCHAR(16) NOT NULL
);

CREATE TABLE carts (
    id UUID PRIMARY KEY,
    customer_id UUID REFERENCES customers(id),
    guest_token VARCHAR(64),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX carts_guest_token_idx ON carts(guest_token);

CREATE TABLE cart_items (
    id UUID PRIMARY KEY,
    cart_id UUID NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id),
    variant_id UUID REFERENCES product_variants(id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price_cents BIGINT NOT NULL
);

CREATE TABLE orders (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id),
    cart_id UUID REFERENCES carts(id),
    address_id UUID REFERENCES addresses(id),
    status VARCHAR(32) NOT NULL,
    subtotal_cents BIGINT NOT NULL,
    shipping_cents BIGINT NOT NULL DEFAULT 0,
    total_cents BIGINT NOT NULL,
    shipping_code VARCHAR(64),
    idempotency_key VARCHAR(128) UNIQUE,
    supplier_order_ref VARCHAR(128),
    tracking_code VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    paid_at TIMESTAMPTZ
);

CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id),
    variant_id UUID REFERENCES product_variants(id),
    product_name VARCHAR(512) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price_cents BIGINT NOT NULL
);

CREATE TABLE order_status_history (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    status VARCHAR(32) NOT NULL,
    message TEXT,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    method VARCHAR(16) NOT NULL,
    external_id VARCHAR(128),
    status VARCHAR(32) NOT NULL,
    amount_cents BIGINT NOT NULL,
    pix_qr_code TEXT,
    pix_copy_paste TEXT,
    boleto_barcode TEXT,
    boleto_ticket_url TEXT,
    boleto_due_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE payment_webhook_events (
    id UUID PRIMARY KEY,
    external_event_id VARCHAR(128) NOT NULL UNIQUE,
    payload JSONB NOT NULL,
    processed BOOLEAN NOT NULL DEFAULT FALSE,
    received_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    event_type VARCHAR(128) NOT NULL,
    payload JSONB NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE stock_reservations (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products(id),
    variant_id UUID REFERENCES product_variants(id),
    quantity INTEGER NOT NULL,
    cart_id UUID NOT NULL REFERENCES carts(id),
    expires_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX stock_reservations_expires_idx ON stock_reservations(expires_at);

-- Seed collections
INSERT INTO collections (id, slug, name, description, sort_order) VALUES
    ('a0000001-0000-4000-8000-000000000001', 'nordestina-chic', 'Nordestina Chic', 'Minimalismo inspirado na xilogravura e arquitetura colonial', 1),
    ('a0000001-0000-4000-8000-000000000002', 'mar-conexao', 'Mar e Conexão', 'Joias para o lifestyle náutico e praias do Nordeste', 2),
    ('a0000001-0000-4000-8000-000000000003', 'fe-tradicao', 'Fé e Tradição', 'Medalhas e escapulários com design contemporâneo', 3);

INSERT INTO suppliers (id, code, name, api_base_url) VALUES
    ('b0000001-0000-4000-8000-000000000001', 'silverbene', 'Silverbene', 'https://api.silverbene.com');

INSERT INTO price_rules (id, supplier_id, markup_percent) VALUES
    ('c0000001-0000-4000-8000-000000000001', 'b0000001-0000-4000-8000-000000000001', 200.00);

-- Demo products for local dev
INSERT INTO products (id, supplier_id, supplier_sku, slug, name, description, cost_cents, price_cents, stock) VALUES
    ('d0000001-0000-4000-8000-000000000001', 'b0000001-0000-4000-8000-000000000001', 'SB-001', 'colar-xilogravura-minimal', 'Colar Xilogravura Minimal', 'Prata 925 com pingente geométrico inspirado na arte popular pernambucana.', 6000, 18000, 15),
    ('d0000001-0000-4000-8000-000000000002', 'b0000001-0000-4000-8000-000000000001', 'SB-002', 'brinco-mar-coral', 'Brinco Mar Coral', 'Brincos em prata 925 com detalhe náutico para o verão nordestino.', 5500, 16500, 20),
    ('d0000001-0000-4000-8000-000000000003', 'b0000001-0000-4000-8000-000000000001', 'SB-003', 'escapulario-fé-moderno', 'Escapulário Fé Moderno', 'Escapulário contemporâneo em prata 925 certificada.', 5000, 15000, 25);

UPDATE products SET search_vector = to_tsvector('portuguese', name || ' ' || COALESCE(description, ''));

INSERT INTO product_images (id, product_id, url, sort_order) VALUES
    ('e0000001-0000-4000-8000-000000000001', 'd0000001-0000-4000-8000-000000000001', 'https://placehold.co/600x600/F0EDE8/B8956B?text=Colar', 0),
    ('e0000001-0000-4000-8000-000000000002', 'd0000001-0000-4000-8000-000000000002', 'https://placehold.co/600x600/F0EDE8/B8956B?text=Brinco', 0),
    ('e0000001-0000-4000-8000-000000000003', 'd0000001-0000-4000-8000-000000000003', 'https://placehold.co/600x600/F0EDE8/B8956B?text=Escapulario', 0);

INSERT INTO collection_products (collection_id, product_id) VALUES
    ('a0000001-0000-4000-8000-000000000001', 'd0000001-0000-4000-8000-000000000001'),
    ('a0000001-0000-4000-8000-000000000002', 'd0000001-0000-4000-8000-000000000002'),
    ('a0000001-0000-4000-8000-000000000003', 'd0000001-0000-4000-8000-000000000003');

-- Bootstrap admin (password: admin123 — bcrypt)
INSERT INTO customers (id, email, password_hash, display_name, role, email_verified) VALUES
    ('f0000001-0000-4000-8000-000000000001', 'admin@prata925.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', 'ADMIN', TRUE);
