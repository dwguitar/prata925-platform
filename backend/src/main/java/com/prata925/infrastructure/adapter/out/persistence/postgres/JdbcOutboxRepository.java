package com.prata925.infrastructure.adapter.out.persistence.postgres;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prata925.domain.model.OutboxEventRecord;
import com.prata925.domain.port.out.OutboxRepositoryPort;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOutboxRepository implements OutboxRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    public JdbcOutboxRepository(NamedParameterJdbcTemplate jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
    }

    @Override
    public OutboxEventRecord save(String eventType, Map<String, Object> payload) {
        UUID id = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO outbox_events (id, event_type, payload, published)
                VALUES (:id, :eventType, CAST(:payload AS jsonb), FALSE)
                """,
                new MapSqlParameterSource()
                        .addValue("id", id)
                        .addValue("eventType", eventType)
                        .addValue("payload", toJson(payload)));
        return new OutboxEventRecord(id, eventType, payload, false, java.time.Instant.now());
    }

    @Override
    public List<OutboxEventRecord> findUnpublished(int limit) {
        return jdbc.query(
                """
                SELECT * FROM outbox_events WHERE published = FALSE
                ORDER BY created_at ASC LIMIT :limit
                """,
                new MapSqlParameterSource("limit", limit),
                (rs, rowNum) -> mapEvent(rs));
    }

    @Override
    public void markPublished(UUID id) {
        jdbc.update(
                "UPDATE outbox_events SET published = TRUE WHERE id = :id",
                new MapSqlParameterSource("id", id));
    }

    private OutboxEventRecord mapEvent(ResultSet rs) throws SQLException {
        try {
            Map<String, Object> payload = objectMapper.readValue(rs.getString("payload"), new TypeReference<>() {});
            Timestamp created = rs.getTimestamp("created_at");
            return new OutboxEventRecord(
                    rs.getObject("id", UUID.class),
                    rs.getString("event_type"),
                    payload,
                    rs.getBoolean("published"),
                    created.toInstant());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse outbox payload", e);
        }
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
