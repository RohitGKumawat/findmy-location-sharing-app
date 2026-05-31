package com.rohit.findmy.user;

import com.rohit.findmy.common.ApiException;
import com.rohit.findmy.dto.Dtos.UserSummary;
import com.rohit.findmy.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new UserPrincipal(user.getId(), user.getEmail(), user.getPasswordHash(), user.getDisplayName());
    }

    @Transactional(readOnly = true)
    public AppUser byId(UUID id) {
        return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional(readOnly = true)
    public AppUser byEmail(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public UserSummary summary(AppUser user) {
        return new UserSummary(user.getId(), user.getEmail(), user.getDisplayName(), user.getAvatarUrl(),
                user.isInvisibleMode(), user.getPrivacyMode(), user.getLastSeenAt());
    }

    public boolean online(AppUser user) {
        return user.getLastSeenAt() != null && user.getLastSeenAt().isAfter(Instant.now().minus(Duration.ofSeconds(45)));
    }
}
