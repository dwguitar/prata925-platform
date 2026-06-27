package com.prata925.application.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prata925.domain.exception.ConflictException;
import com.prata925.domain.model.Customer;
import com.prata925.domain.model.CustomerRole;
import com.prata925.infrastructure.adapter.in.web.dto.RegisterRequest;
import com.prata925.infrastructure.security.JwtService;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private com.prata925.domain.port.out.CustomerRepositoryPort customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(customerRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("user@test.local");
        request.setPassword("password123");
        request.setDisplayName("User");
        when(customerRepository.findByEmail("user@test.local"))
                .thenReturn(Optional.of(new Customer(
                        UUID.randomUUID(),
                        "user@test.local",
                        "hash",
                        "User",
                        CustomerRole.CUSTOMER,
                        false,
                        null,
                        null)));

        assertThatThrownBy(() -> authService.register(request)).isInstanceOf(ConflictException.class);
        verify(customerRepository, never()).save(any());
    }
}
