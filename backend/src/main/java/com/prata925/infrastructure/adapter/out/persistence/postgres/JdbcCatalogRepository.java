package com.prata925.infrastructure.adapter.out.persistence.postgres;

import com.prata925.domain.model.CollectionRecord;
import com.prata925.domain.model.ProductRecord;
import com.prata925.domain.model.ProductVariantRecord;
import com.prata925.domain.model.SupplierProduct;
import com.prata925.domain.model.SyncRunRecord;
import com.prata925.domain.port.out.CatalogRepositoryPort;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCatalogRepository implements CatalogRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcCatalogRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CollectionRecord> findAllCollections() {
        return jdbc.query(
                "SELECT slug, name, description, image_url FROM collections ORDER BY sort_order",
                (rs, rowNum) -> new CollectionRecord(
                        rs.getString("slug"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("image_url")));
    }

    @Override
    public List<ProductRecord> findProductsByCollection(
            String slug, BigDecimal minPrice, BigDecimal maxPrice, boolean availableOnly) {
        StringBuilder sql = new StringBuilder(
                """
                SELECT p.*, c.slug AS collection_slug,
                       (SELECT url FROM product_images pi WHERE pi.product_id = p.id ORDER BY sort_order LIMIT 1) AS image_url
                FROM products p
                JOIN collection_products cp ON cp.product_id = p.id
                JOIN collections c ON c.id = cp.collection_id
                WHERE c.slug = :slug AND p.deleted_at IS NULL AND p.active = TRUE
                """);
        MapSqlParameterSource params = new MapSqlParameterSource("slug", slug);
        if (minPrice != null) {
            sql.append(" AND p.price_cents >= :minPrice");
            params.addValue("minPrice", minPrice.longValue());
        }
        if (maxPrice != null) {
            sql.append(" AND p.price_cents <= :maxPrice");
            params.addValue("maxPrice", maxPrice.longValue());
        }
        if (availableOnly) {
            sql.append(" AND p.stock > 0");
        }
        sql.append(" ORDER BY p.name");
        return jdbc.query(sql.toString(), params, (rs, rowNum) -> mapSummaryProduct(rs));
    }

    @Override
    public Optional<ProductRecord> findBySlug(String slug) {
        return findProduct("p.slug = :slug", new MapSqlParameterSource("slug", slug));
    }

    @Override
    public Optional<ProductRecord> findById(UUID id) {
        return findProduct("p.id = :id", new MapSqlParameterSource("id", id));
    }

    @Override
    public List<ProductRecord> search(String query, int limit) {
        return jdbc.query(
                """
                SELECT p.*, NULL AS collection_slug,
                       (SELECT url FROM product_images pi WHERE pi.product_id = p.id ORDER BY sort_order LIMIT 1) AS image_url
                FROM products p
                WHERE p.deleted_at IS NULL AND p.active = TRUE
                  AND p.search_vector @@ plainto_tsquery('portuguese', :q)
                ORDER BY ts_rank(p.search_vector, plainto_tsquery('portuguese', :q)) DESC
                LIMIT :limit
                """,
                new MapSqlParameterSource().addValue("q", query).addValue("limit", limit),
                (rs, rowNum) -> mapSummaryProduct(rs));
    }

    @Override
    public List<ProductRecord> findRecommendations(String slug, int limit) {
        return jdbc.query(
                """
                SELECT p.*, c.slug AS collection_slug,
                       (SELECT url FROM product_images pi WHERE pi.product_id = p.id ORDER BY sort_order LIMIT 1) AS image_url
                FROM products p
                JOIN collection_products cp ON cp.product_id = p.id
                JOIN collections c ON c.id = cp.collection_id
                WHERE p.slug <> :slug AND p.deleted_at IS NULL AND p.active = TRUE AND p.stock > 0
                ORDER BY p.updated_at DESC
                LIMIT :limit
                """,
                new MapSqlParameterSource().addValue("slug", slug).addValue("limit", limit),
                (rs, rowNum) -> mapSummaryProduct(rs));
    }

    @Override
    public int countLowStockProducts(int threshold) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM products WHERE active = TRUE AND deleted_at IS NULL AND stock <= :threshold",
                new MapSqlParameterSource("threshold", threshold),
                Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public UUID findSupplierIdByCode(String code) {
        return jdbc.queryForObject(
                "SELECT id FROM suppliers WHERE code = :code",
                new MapSqlParameterSource("code", code),
                UUID.class);
    }

    @Override
    public void upsertSupplierProduct(UUID supplierId, SupplierProduct product, long priceCents) {
        String slug = slugify(product.name());
        Optional<UUID> existing = jdbc.query(
                        "SELECT id FROM products WHERE supplier_sku = :sku",
                        new MapSqlParameterSource("sku", product.supplierSku()),
                        (rs, rowNum) -> rs.getObject("id", UUID.class))
                .stream()
                .findFirst();
        if (existing.isPresent()) {
            jdbc.update(
                    """
                    UPDATE products SET name = :name, description = :description, cost_cents = :cost,
                        price_cents = :price, stock = :stock, updated_at = NOW(),
                        search_vector = to_tsvector('portuguese', :name || ' ' || COALESCE(:description, ''))
                    WHERE id = :id
                    """,
                    new MapSqlParameterSource()
                            .addValue("name", product.name())
                            .addValue("description", product.description())
                            .addValue("cost", product.costCents())
                            .addValue("price", priceCents)
                            .addValue("stock", product.stock())
                            .addValue("id", existing.get()));
            return;
        }
        UUID productId = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO products (id, supplier_id, supplier_sku, slug, name, description, cost_cents, price_cents, stock, search_vector)
                VALUES (:id, :supplierId, :sku, :slug, :name, :description, :cost, :price, :stock,
                        to_tsvector('portuguese', :name || ' ' || COALESCE(:description, '')))
                """,
                new MapSqlParameterSource()
                        .addValue("id", productId)
                        .addValue("supplierId", supplierId)
                        .addValue("sku", product.supplierSku())
                        .addValue("slug", slug)
                        .addValue("name", product.name())
                        .addValue("description", product.description())
                        .addValue("cost", product.costCents())
                        .addValue("price", priceCents)
                        .addValue("stock", product.stock()));
        if (product.imageUrl() != null) {
            jdbc.update(
                    "INSERT INTO product_images (id, product_id, url, sort_order) VALUES (:id, :productId, :url, 0)",
                    new MapSqlParameterSource()
                            .addValue("id", UUID.randomUUID())
                            .addValue("productId", productId)
                            .addValue("url", product.imageUrl()));
        }
        if (product.collectionSlug() != null) {
            jdbc.update(
                    """
                    INSERT INTO collection_products (collection_id, product_id)
                    SELECT c.id, :productId FROM collections c WHERE c.slug = :collectionSlug
                    ON CONFLICT DO NOTHING
                    """,
                    new MapSqlParameterSource()
                            .addValue("productId", productId)
                            .addValue("collectionSlug", product.collectionSlug()));
        }
    }

    @Override
    public SyncRunRecord startSyncRun(UUID supplierId) {
        UUID id = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO supplier_sync_runs (id, supplier_id, status, products_synced)
                VALUES (:id, :supplierId, 'RUNNING', 0)
                """,
                new MapSqlParameterSource().addValue("id", id).addValue("supplierId", supplierId));
        return new SyncRunRecord(id, "RUNNING", 0, null, java.time.Instant.now(), null);
    }

    @Override
    public void finishSyncRun(UUID runId, String status, int productsSynced, String message) {
        jdbc.update(
                """
                UPDATE supplier_sync_runs SET status = :status, products_synced = :count,
                    message = :message, finished_at = NOW()
                WHERE id = :id
                """,
                new MapSqlParameterSource()
                        .addValue("status", status)
                        .addValue("count", productsSynced)
                        .addValue("message", message)
                        .addValue("id", runId));
    }

    @Override
    public Optional<SyncRunRecord> findLatestSyncRun(UUID supplierId) {
        return jdbc.query(
                        """
                        SELECT * FROM supplier_sync_runs WHERE supplier_id = :supplierId
                        ORDER BY started_at DESC LIMIT 1
                        """,
                        new MapSqlParameterSource("supplierId", supplierId),
                        (rs, rowNum) -> mapSyncRun(rs))
                .stream()
                .findFirst();
    }

    private Optional<ProductRecord> findProduct(String where, MapSqlParameterSource params) {
        List<ProductRecord> products = jdbc.query(
                """
                SELECT p.*,
                       (SELECT c.slug FROM collection_products cp JOIN collections c ON c.id = cp.collection_id
                        WHERE cp.product_id = p.id LIMIT 1) AS collection_slug,
                       (SELECT url FROM product_images pi WHERE pi.product_id = p.id ORDER BY sort_order LIMIT 1) AS image_url
                FROM products p WHERE
                """
                        + where
                        + " AND p.deleted_at IS NULL",
                params,
                (rs, rowNum) -> mapDetailProduct(rs));
        return products.stream().findFirst();
    }

    private ProductRecord mapSummaryProduct(ResultSet rs) throws SQLException {
        return new ProductRecord(
                rs.getObject("id", UUID.class),
                rs.getString("slug"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getLong("price_cents"),
                rs.getLong("cost_cents"),
                rs.getInt("stock"),
                rs.getBoolean("certification_925"),
                rs.getBoolean("active"),
                rs.getString("collection_slug"),
                rs.getString("image_url"),
                List.of(),
                List.of());
    }

    private ProductRecord mapDetailProduct(ResultSet rs) throws SQLException {
        UUID productId = rs.getObject("id", UUID.class);
        List<ProductVariantRecord> variants = jdbc.query(
                "SELECT * FROM product_variants WHERE product_id = :id",
                new MapSqlParameterSource("id", productId),
                (vrs, rowNum) -> new ProductVariantRecord(
                        vrs.getObject("id", UUID.class),
                        vrs.getString("sku"),
                        vrs.getString("label"),
                        vrs.getObject("price_cents") != null ? vrs.getLong("price_cents") : null,
                        vrs.getInt("stock")));
        List<String> images = jdbc.query(
                "SELECT url FROM product_images WHERE product_id = :id ORDER BY sort_order",
                new MapSqlParameterSource("id", productId),
                (irs, rowNum) -> irs.getString("url"));
        return new ProductRecord(
                productId,
                rs.getString("slug"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getLong("price_cents"),
                rs.getLong("cost_cents"),
                rs.getInt("stock"),
                rs.getBoolean("certification_925"),
                rs.getBoolean("active"),
                rs.getString("collection_slug"),
                images.isEmpty() ? null : images.getFirst(),
                variants,
                images);
    }

    private SyncRunRecord mapSyncRun(ResultSet rs) throws SQLException {
        Timestamp finished = rs.getTimestamp("finished_at");
        Timestamp started = rs.getTimestamp("started_at");
        return new SyncRunRecord(
                rs.getObject("id", UUID.class),
                rs.getString("status"),
                rs.getInt("products_synced"),
                rs.getString("message"),
                started.toInstant(),
                finished != null ? finished.toInstant() : null);
    }

    static String slugify(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return normalized.isBlank() ? UUID.randomUUID().toString().substring(0, 8) : normalized;
    }
}
