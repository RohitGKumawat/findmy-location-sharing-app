package com.rohit.findmy.auth;

import com.rohit.findmy.common.ApiException;
import com.rohit.findmy.dto.Dtos.*;
import com.rohit.findmy.security.JwtService;
import com.rohit.findmy.security.UserPrincipal;
import com.rohit.findmy.user.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final UserService userService;

    @Value("${app.jwt.refresh-token-ms}")
    private long refreshTokenMs;

    public AuthService(UserRepository users, RefreshTokenRepository refreshTokens,
                       PasswordResetTokenRepository resetTokens, PasswordEncoder encoder,
                       AuthenticationManager authManager, JwtService jwt, UserService userService) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.resetTokens = resetTokens;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
        this.userService = userService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest req) {
        if (users.existsByEmailIgnoreCase(req.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        AppUser user = new AppUser();
        user.setEmail(req.email().toLowerCase());
        user.setDisplayName(req.displayName());
        user.setPasswordHash(encoder.encode(req.password()));
        user.setAvatarUrl("https://api.dicebear.com/8.x/initials/svg?seed=" + req.displayName().replace(" ", "%20"));
        user.setLastSeenAt(Instant.now());
        users.save(user);
        return issue(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        AppUser user = users.findByEmailIgnoreCase(req.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        user.setLastSeenAt(Instant.now());
        return issue(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest req) {
        RefreshToken token = refreshTokens.findByToken(req.refreshToken())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token expired or revoked");
        }
        return issue(token.getUser());
    }

    @Transactional
    public MessageResponse logout(LogoutRequest req) {
        refreshTokens.findByToken(req.refreshToken()).ifPresent(t -> t.setRevoked(true));
        return new MessageResponse("Logged out");
    }

    @Transactional
    public ForgotPasswordResponse forgot(ForgotPasswordRequest req) {
        AppUser user = users.findByEmailIgnoreCase(req.email()).orElse(null);
        if (user == null) return new ForgotPasswordResponse("If this email exists, a reset link has been created.", null);

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiresAt(Instant.now().plusSeconds(1800));
        resetTokens.save(token);
        return new ForgotPasswordResponse("Reset token created. Add email sending for production.", token.getToken());
    }

    @Transactional
    public MessageResponse reset(ResetPasswordRequest req) {
        PasswordResetToken token = resetTokens.findByToken(req.token())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid reset token"));
        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Reset token expired or used");
        }
        token.getUser().setPasswordHash(encoder.encode(req.newPassword()));
        token.setUsed(true);
        return new MessageResponse("Password reset successful");
    }

    private AuthResponse issue(AppUser user) {
        UserPrincipal principal = new UserPrincipal(user.getId(), user.getEmail(), user.getPasswordHash(), user.getDisplayName());
        RefreshToken refresh = new RefreshToken();
        refresh.setUser(user);
        refresh.setToken(UUID.randomUUID().toString());
        refresh.setExpiresAt(Instant.now().plusMillis(refreshTokenMs));
        refreshTokens.save(refresh);
        return new AuthResponse(jwt.generate(principal), refresh.getToken(), userService.summary(user));
    }
}
