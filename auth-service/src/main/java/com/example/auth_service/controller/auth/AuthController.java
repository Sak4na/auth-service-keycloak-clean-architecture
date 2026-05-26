package com.example.auth_service.controller.auth;


import com.example.auth_service.application.dto.*;
import com.example.auth_service.application.service.GoogleCallbackService;
import com.example.auth_service.application.service.KeycloakStatusService;
import com.example.auth_service.application.service.LoginService;
import com.example.auth_service.application.service.LogoutService;
import com.example.auth_service.application.service.RefreshTokenService;
import com.example.auth_service.application.service.RegisterService;
import com.example.auth_service.common.response.ApiResponse;
import com.example.auth_service.controller.auth.Dto.Response.KeycloakStatusResponse;
import com.example.auth_service.controller.auth.Dto.Request.LoginRequest;
import com.example.auth_service.controller.auth.Dto.Response.LoginResponse;
import com.example.auth_service.controller.auth.Dto.Request.RegisterRequest;
import com.example.auth_service.controller.auth.Dto.Response.RegisterResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping({"/api/auth"})
@AllArgsConstructor
public class AuthController {
    private final LoginService loginService;
    private final RegisterService registerService;
    private final KeycloakStatusService keycloakStatusService;
    private final RefreshTokenService refreshTokenService;
    private final LogoutService logoutService;
    private final GoogleCallbackService googleCallbackService;

    @GetMapping("/keycloak/status")
    public ResponseEntity<ApiResponse<KeycloakStatusResponse>> keycloakStatus() {
        KeycloakStatusResult result = keycloakStatusService.check();
        KeycloakStatusResponse response = KeycloakStatusResponse.from(result);
        return ResponseEntity.ok(ApiResponse.success("Keycloak status", response));
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResult result = loginService.login(new LoginCommand(
                request.email(),
                request.password()
        ));
        LoginResponse response = LoginResponse.from(result);
        return ResponseEntity.ok(ApiResponse.success("Login success", response));
    }

    @GetMapping("/google/callback")
    public ResponseEntity<ApiResponse<LoginResponse>> googleCallback(
            @RequestParam String code,
            @RequestParam(name = "redirect_uri", required = false) String redirectUri,
            @RequestParam(name = "redirectUri", required = false) String redirectUriCamel
    ) {
        LoginResult result = googleCallbackService.exchangeCode(
                extractAuthorizationCode(code),
                redirectUri != null ? redirectUri : redirectUriCamel
        );
        LoginResponse response = LoginResponse.from(result);
        return ResponseEntity.ok(ApiResponse.success("Google callback success", response));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResult result = registerService.register(new RegisterCommand(
                request.username(),
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName()
        ));
        RegisterResponse response = RegisterResponse.from(result);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Register success", response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        LoginResult result = refreshTokenService.refresh(request.refreshToken());
        LoginResponse response = LoginResponse.from(result);
        return ResponseEntity.ok(ApiResponse.success("Refresh token success", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequest request) {
        logoutService.logout(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.success("Logout success", null));
    }

    private String extractAuthorizationCode(String code) {
        String value = code.trim();
        int codeIndex = value.lastIndexOf("code=");
        if (codeIndex < 0) {
            return value;
        }

        String extracted = value.substring(codeIndex + "code=".length());
        int nextParamIndex = extracted.indexOf('&');
        if (nextParamIndex >= 0) {
            extracted = extracted.substring(0, nextParamIndex);
        }
        return URLDecoder.decode(extracted, StandardCharsets.UTF_8);
    }
}
