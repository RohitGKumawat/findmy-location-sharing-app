package com.rohit.findmy.auth;

import com.rohit.findmy.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody SignupRequest req) { return service.signup(req); }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) { return service.login(req); }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest req) { return service.refresh(req); }

    @PostMapping("/logout")
    public MessageResponse logout(@Valid @RequestBody LogoutRequest req) { return service.logout(req); }

    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgot(@Valid @RequestBody ForgotPasswordRequest req) { return service.forgot(req); }

    @PostMapping("/reset-password")
    public MessageResponse reset(@Valid @RequestBody ResetPasswordRequest req) { return service.reset(req); }
}
