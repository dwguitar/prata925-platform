CREATE TABLE IF NOT EXISTS suppliers (
    id UUID PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    api_base_url VARCHAR(512),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS supplier_sync_runs (
    id UUID PRIMARY KEY,
    supplier_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL,
    products_synced INTEGER NOT NULL DEFAULT 0,
    message VARCHAR(1024),
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS collections (
    id UUID PRIMARY KEY,
    slug VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1024),
    image_url VARCHAR(1024),
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS products (
    id UUID PRIMARY KEY,
    supplier_id UUID,
    supplier_sku VARCHAR(128),
    slug VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(512) NOT NULL,
    description VARCHAR(1024),
    cost_cents BIGINT NOT NULL DEFAULT 0,
    price_cents BIGINT NOT NULL,
    certification_925 BOOLEAN NOT NULL DEFAULT TRUE,
    stock INTEGER NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    search_vector VARCHAR(1024),
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS product_variants (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    sku VARCHAR(128) NOT NULL UNIQUE,
    label VARCHAR(255),
    price_cents BIGINT,
    stock INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS product_images (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    url VARCHAR(1024) NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS collection_products (
    collection_id UUID NOT NULL,
    product_id UUID NOT NULL,
    PRIMARY KEY (collection_id, product_id)
);

CREATE TABLE IF NOT EXISTS customers (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(255),
    role VARCHAR(32) NOT NULL DEFAULT 'CUSTOMER',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    refresh_token_hash VARCHAR(255),
    refresh_token_expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS addresses (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    label VARCHAR(64),
    street VARCHAR(255) NOT NULL,
    number VARCHAR(32) NOT NULL,
    complement VARCHAR(255),
    neighborhood VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    state VARCHAR(8) NOT NULL,
    zip_code VARCHAR(16) NOT NULL
);

CREATE TABLE IF NOT EXISTS carts (
    id UUID PRIMARY KEY,
    customer_id UUID,
    guest_token VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cart_items (
    id UUID PRIMARY KEY,
    cart_id UUID NOT NULL,
    product_id UUID NOT NULL,
    variant_id UUID,
    quantity INTEGER NOT NULL,
    unit_price_cents BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    cart_id UUID,
    address_id UUID,
    status VARCHAR(32) NOT NULL,
    subtotal_cents BIGINT NOT NULL,
    shipping_cents BIGINT NOT NULL DEFAULT 0,
    total_cents BIGINT NOT NULL,
    shipping_code VARCHAR(64),
    idempotency_key VARCHAR(128) UNIQUE,
    supplier_order_ref VARCHAR(128),
    tracking_code VARCHAR(128),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    product_id UUID NOT NULL,
    variant_id UUID,
    product_name VARCHAR(512) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price_cents BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS order_status_history (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL,
    message VARCHAR(1024),
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS payments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    method VARCHAR(16) NOT NULL,
    external_id VARCHAR(128),
    status VARCHAR(32) NOT NULL,
    amount_cents BIGINT NOT NULL,
    pix_qr_code VARCHAR(1024),
    pix_copy_paste VARCHAR(1024),
    boleto_barcode VARCHAR(128),
    boleto_ticket_url VARCHAR(1024),
    boleto_due_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS payment_webhook_events (
    id UUID PRIMARY KEY,
    external_event_id VARCHAR(128) NOT NULL UNIQUE,
    payload VARCHAR(4096) NOT NULL,
    processed BOOLEAN NOT NULL DEFAULT FALSE,
    received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id UUID PRIMARY KEY,
    event_type VARCHAR(128) NOT NULL,
    payload VARCHAR(4096) NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS stock_reservations (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    variant_id UUID,
    quantity INTEGER NOT NULL,
    cart_id UUID NOT NULL,
    expires_at TIMESTAMP NOT NULL
);

INSERT INTO collections (id, slug, name, description, sort_order) VALUES
    ('a0000001-0000-4000-8000-000000000001', 'nordestina-chic', 'Nordestina Chic', 'Test', 1);

INSERT INTO suppliers (id, code, name) VALUES
    ('b0000001-0000-4000-8000-000000000001', 'silverbene', 'Silverbene');

INSERT INTO products (id, supplier_id, supplier_sku, slug, name, description, cost_cents, price_cents, stock) VALUES
    ('d0000001-0000-4000-8000-000000000001', 'b0000001-0000-4000-8000-000000000001', 'SB-001', 'colar-test', 'Colar Test', 'Desc', 6000, 18000, 15);

INSERT INTO collection_products (collection_id, product_id) VALUES
    ('a0000001-0000-4000-8000-000000000001', 'd0000001-0000-4000-8000-000000000001');
