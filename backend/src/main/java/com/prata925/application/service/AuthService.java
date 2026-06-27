package com.prata925.application.service;

import com.prata925.domain.exception.BadRequestException;
import com.prata925.domain.exception.ConflictException;
import com.prata925.domain.exception.UnauthorizedException;
import com.prata925.domain.model.Address;
import com.prata925.domain.model.Customer;
import com.prata925.domain.model.CustomerRole;
import com.prata925.domain.port.out.CustomerRepositoryPort;
import com.prata925.infrastructure.adapter.in.web.dto.AddressRequest;
import com.prata925.infrastructure.adapter.in.web.dto.AuthSessionResponse;
import com.prata925.infrastructure.adapter.in.web.dto.CustomerProfile;
import com.prata925.infrastructure.adapter.in.web.dto.LoginRequest;
import com.prata925.infrastructure.adapter.in.web.dto.RegisterRequest;
import com.prata925.infrastructure.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final String ADMIN_EMAIL = "admin@prata925.local";

    private final CustomerRepositoryPort customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            CustomerRepositoryPort customerRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public record SessionResult(AuthSessionResponse body, String accessToken, String refreshToken) {}

    @EventListener(ApplicationReadyEvent.class)
    public void ensureBootstrapAdminPassword() {
        customerRepository.findByEmail(ADMIN_EMAIL).ifPresent(admin -> {
            if (!passwordEncoder.matches("admin123", admin.passwordHash())) {
                customerRepository.updatePassword(admin.id(), passwordEncoder.encode("admin123"));
            }
        });
    }

    public void register(RegisterRequest request) {
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("E-mail já cadastrado");
        }
        Customer customer = new Customer(
                UUID.randomUUID(),
                request.getEmail().toLowerCase(),
                passwordEncoder.encode(request.getPassword()),
                request.getDisplayName(),
                CustomerRole.CUSTOMER,
                false,
                null,
                null);
        customerRepository.save(customer);
    }

    public SessionResult login(LoginRequest request) {
        Customer customer = customerRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Credenciais inválidas"));
        if (!passwordEncoder.matches(request.getPassword(), customer.passwordHash())) {
            throw new UnauthorizedException("Credenciais inválidas");
        }
        return buildSession(customer);
    }

    public void logout(UUID customerId) {
        customerRepository.clearRefreshToken(customerId);
    }

    public CustomerProfile getProfile(UUID customerId) {
        Customer customer = customerRepository
                .findById(customerId)
                .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado"));
        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerId(customer.id());
        profile.setEmail(customer.email());
        profile.setDisplayName(customer.displayName());
        profile.setRole(customer.role().name());
        return profile;
    }

    public List<com.prata925.infrastructure.adapter.in.web.dto.Address> listAddresses(UUID customerId) {
        return customerRepository.findAddressesByCustomerId(customerId).stream()
                .map(DtoMapper::toAddressDto)
                .toList();
    }

    public com.prata925.infrastructure.adapter.in.web.dto.Address createAddress(UUID customerId, AddressRequest request) {
        if (request.getZipCode() == null || request.getZipCode().isBlank()) {
            throw new BadRequestException("CEP obrigatório");
        }
        Address address = new Address(
                UUID.randomUUID(),
                customerId,
                request.getLabel(),
                request.getStreet(),
                request.getNumber(),
                request.getComplement(),
                request.getNeighborhood(),
                request.getCity(),
                request.getState(),
                request.getZipCode());
        return DtoMapper.toAddressDto(customerRepository.saveAddress(address));
    }

    private SessionResult buildSession(Customer customer) {
        String accessToken = jwtService.generateAccessToken(customer);
        String refreshToken = generateRefreshToken();
        customerRepository.updateRefreshToken(
                customer.id(), hashToken(refreshToken), Instant.now().plus(14, ChronoUnit.DAYS));
        AuthSessionResponse body = new AuthSessionResponse();
        body.setCustomerId(customer.id());
        body.setEmail(customer.email());
        body.setDisplayName(customer.displayName());
        body.setRole(customer.role().name());
        return new SessionResult(body, accessToken, refreshToken);
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
