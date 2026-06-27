package com.prata925.domain.port.out;

import com.prata925.domain.model.Address;
import com.prata925.domain.model.Customer;
import com.prata925.domain.model.CustomerRole;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepositoryPort {
    Optional<Customer> findById(UUID id);

    Optional<Customer> findByEmail(String email);

    Customer save(Customer customer);

    void updatePassword(UUID customerId, String passwordHash);

    void updateRefreshToken(UUID customerId, String refreshHash, Instant expiresAt);

    void clearRefreshToken(UUID customerId);

    List<Address> findAddressesByCustomerId(UUID customerId);

    Address saveAddress(Address address);
}
