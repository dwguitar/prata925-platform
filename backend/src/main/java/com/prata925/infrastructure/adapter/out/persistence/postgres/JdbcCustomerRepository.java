package com.prata925.infrastructure.adapter.out.persistence.postgres;

import com.prata925.domain.model.Address;
import com.prata925.domain.model.Customer;
import com.prata925.domain.model.CustomerRole;
import com.prata925.domain.port.out.CustomerRepositoryPort;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCustomerRepository implements CustomerRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcCustomerRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return jdbc.query(
                        "SELECT * FROM customers WHERE id = :id",
                        new MapSqlParameterSource("id", id),
                        (rs, rowNum) -> mapCustomer(rs))
                .stream()
                .findFirst();
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return jdbc.query(
                        "SELECT * FROM customers WHERE email = :email",
                        new MapSqlParameterSource("email", email.toLowerCase()),
                        (rs, rowNum) -> mapCustomer(rs))
                .stream()
                .findFirst();
    }

    @Override
    public Customer save(Customer customer) {
        jdbc.update(
                """
                INSERT INTO customers (id, email, password_hash, display_name, role, email_verified)
                VALUES (:id, :email, :passwordHash, :displayName, :role, :emailVerified)
                """,
                new MapSqlParameterSource()
                        .addValue("id", customer.id())
                        .addValue("email", customer.email().toLowerCase())
                        .addValue("passwordHash", customer.passwordHash())
                        .addValue("displayName", customer.displayName())
                        .addValue("role", customer.role().name())
                        .addValue("emailVerified", customer.emailVerified()));
        return customer;
    }

    @Override
    public void updatePassword(UUID customerId, String passwordHash) {
        jdbc.update(
                "UPDATE customers SET password_hash = :hash WHERE id = :id",
                new MapSqlParameterSource().addValue("hash", passwordHash).addValue("id", customerId));
    }

    @Override
    public void updateRefreshToken(UUID customerId, String refreshHash, Instant expiresAt) {
        jdbc.update(
                """
                UPDATE customers SET refresh_token_hash = :hash, refresh_token_expires_at = :expires
                WHERE id = :id
                """,
                new MapSqlParameterSource()
                        .addValue("hash", refreshHash)
                        .addValue("expires", Timestamp.from(expiresAt))
                        .addValue("id", customerId));
    }

    @Override
    public void clearRefreshToken(UUID customerId) {
        jdbc.update(
                "UPDATE customers SET refresh_token_hash = NULL, refresh_token_expires_at = NULL WHERE id = :id",
                new MapSqlParameterSource("id", customerId));
    }

    @Override
    public List<Address> findAddressesByCustomerId(UUID customerId) {
        return jdbc.query(
                "SELECT * FROM addresses WHERE customer_id = :customerId ORDER BY label NULLS LAST",
                new MapSqlParameterSource("customerId", customerId),
                (rs, rowNum) -> mapAddress(rs));
    }

    @Override
    public Address saveAddress(Address address) {
        jdbc.update(
                """
                INSERT INTO addresses (id, customer_id, label, street, number, complement, neighborhood, city, state, zip_code)
                VALUES (:id, :customerId, :label, :street, :number, :complement, :neighborhood, :city, :state, :zipCode)
                """,
                new MapSqlParameterSource()
                        .addValue("id", address.id())
                        .addValue("customerId", address.customerId())
                        .addValue("label", address.label())
                        .addValue("street", address.street())
                        .addValue("number", address.number())
                        .addValue("complement", address.complement())
                        .addValue("neighborhood", address.neighborhood())
                        .addValue("city", address.city())
                        .addValue("state", address.state())
                        .addValue("zipCode", address.zipCode()));
        return address;
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        Timestamp refreshExp = rs.getTimestamp("refresh_token_expires_at");
        return new Customer(
                rs.getObject("id", UUID.class),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("display_name"),
                CustomerRole.valueOf(rs.getString("role")),
                rs.getBoolean("email_verified"),
                rs.getString("refresh_token_hash"),
                refreshExp != null ? refreshExp.toInstant() : null);
    }

    private Address mapAddress(ResultSet rs) throws SQLException {
        return new Address(
                rs.getObject("id", UUID.class),
                rs.getObject("customer_id", UUID.class),
                rs.getString("label"),
                rs.getString("street"),
                rs.getString("number"),
                rs.getString("complement"),
                rs.getString("neighborhood"),
                rs.getString("city"),
                rs.getString("state"),
                rs.getString("zip_code"));
    }
}
