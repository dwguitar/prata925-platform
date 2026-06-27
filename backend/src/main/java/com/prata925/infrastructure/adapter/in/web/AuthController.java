package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.AuthService;
import com.prata925.infrastructure.adapter.in.web.api.AuthApi;
import com.prata925.infrastructure.adapter.in.web.dto.Address;
import com.prata925.infrastructure.adapter.in.web.dto.AddressRequest;
import com.prata925.infrastructure.adapter.in.web.dto.AuthSessionResponse;
import com.prata925.infrastructure.adapter.in.web.dto.CustomerProfile;
import com.prata925.infrastructure.adapter.in.web.dto.LoginRequest;
import com.prata925.infrastructure.adapter.in.web.dto.MessageResponse;
import com.prata925.infrastructure.adapter.in.web.dto.RegisterRequest;
import com.prata925.infrastructure.security.AuthCookieService;
import com.prata925.infrastructure.security.CurrentUserSupport;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final AuthCookieService authCookieService;

    public AuthController(AuthService authService, AuthCookieService authCookieService) {
        this.authService = authService;
        this.authCookieService = authCookieService;
    }

    @Override
    public ResponseEntity<MessageResponse> register(RegisterRequest registerRequest) {
        authService.register(registerRequest);
        MessageResponse response = new MessageResponse();
        response.setMessage("Conta criada com sucesso");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<AuthSessionResponse> login(LoginRequest loginRequest) {
        AuthService.SessionResult session = authService.login(loginRequest);
        HttpHeaders headers = authCookieService.sessionHeaders(session.accessToken(), session.refreshToken());
        return ResponseEntity.ok().headers(headers).body(session.body());
    }

    @Override
    public ResponseEntity<Void> logout() {
        UUID customerId = CurrentUserSupport.requireCustomerId();
        authService.logout(customerId);
        return ResponseEntity.noContent().headers(authCookieService.clearSessionHeaders()).build();
    }

    @Override
    public ResponseEntity<CustomerProfile> getCurrentUser() {
        return ResponseEntity.ok(authService.getProfile(CurrentUserSupport.requireCustomerId()));
    }

    @Override
    public ResponseEntity<List<Address>> listAddresses() {
        return ResponseEntity.ok(authService.listAddresses(CurrentUserSupport.requireCustomerId()));
    }

    @Override
    public ResponseEntity<Address> createAddress(AddressRequest addressRequest) {
        Address address = authService.createAddress(CurrentUserSupport.requireCustomerId(), addressRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(address);
    }
}
