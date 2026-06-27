package com.prata925.infrastructure.adapter.out.persistence.postgres;

import com.prata925.domain.port.out.OpsRepositoryPort;
import java.time.LocalDate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOpsRepository implements OpsRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcOpsRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public int countOrdersOn(LocalDate date) {
        Integer count = jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM orders
                WHERE created_at >= :start AND created_at < :end
                """,
                new MapSqlParameterSource()
                        .addValue("start", date.atStartOfDay(java.time.ZoneOffset.UTC))
                        .addValue("end", date.plusDays(1).atStartOfDay(java.time.ZoneOffset.UTC)),
                Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public int countOrdersInMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1);
        Integer count = jdbc.queryForObject(
                """
                SELECT COUNT(*) FROM orders
                WHERE created_at >= :start AND created_at < :end AND status NOT IN ('CANCELLED')
                """,
                new MapSqlParameterSource()
                        .addValue("start", start.atStartOfDay(java.time.ZoneOffset.UTC))
                        .addValue("end", end.atStartOfDay(java.time.ZoneOffset.UTC)),
                Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public long sumGmvInMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1);
        Long sum = jdbc.queryForObject(
                """
                SELECT COALESCE(SUM(total_cents), 0) FROM orders
                WHERE created_at >= :start AND created_at < :end AND status IN ('PAID', 'SENT_TO_SUPPLIER', 'SHIPPED', 'DELIVERED')
                """,
                new MapSqlParameterSource()
                        .addValue("start", start.atStartOfDay(java.time.ZoneOffset.UTC))
                        .addValue("end", end.atStartOfDay(java.time.ZoneOffset.UTC)),
                Long.class);
        return sum != null ? sum : 0L;
    }

    @Override
    public long averageTicketInMonth(int year, int month) {
        int count = countOrdersInMonth(year, month);
        if (count == 0) {
            return 0L;
        }
        return sumGmvInMonth(year, month) / count;
    }
}
