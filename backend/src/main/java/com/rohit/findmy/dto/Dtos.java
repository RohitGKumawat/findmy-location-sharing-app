package com.rohit.findmy.dto;

import com.rohit.findmy.domain.*;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.UUID;

public class Dtos {
    public record SignupRequest(@Email @NotBlank String email, @NotBlank String displayName, @NotBlank @Size(min = 6) String password) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record LogoutRequest(@NotBlank String refreshToken) {}
    public record ForgotPasswordRequest(@Email @NotBlank String email) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min = 6) String newPassword) {}

    public record UserSummary(UUID id, String email, String displayName, String avatarUrl, boolean invisibleMode, PrivacyMode privacyMode, Instant lastSeenAt) {}
    public record AuthResponse(String accessToken, String refreshToken, UserSummary user) {}
    public record MessageResponse(String message) {}
    public record ForgotPasswordResponse(String message, String devResetToken) {}

    public record InviteRequest(@Email @NotBlank String email) {}
    public record FriendResponse(UUID friendshipId, UUID userId, String email, String displayName, String avatarUrl,
                                 FriendshipStatus status, Instant lastSeenAt, boolean online) {}

    public record StartSharingRequest(@NotNull UUID targetUserId, @NotNull SharingDuration duration, boolean exact) {}
    public record SharingResponse(UUID id, UUID ownerId, UUID targetUserId, SharingDuration duration, boolean exact, boolean active, Instant expiresAt) {}

    public record LocationUpdateRequest(@NotNull @Min(-90) @Max(90) Double latitude,
                                        @NotNull @Min(-180) @Max(180) Double longitude,
                                        Double speedKph,
                                        @Min(0) @Max(100) Integer battery,
                                        Instant recordedAt) {}

    public record LocationResponse(UUID userId, String displayName, String avatarUrl,
                                   double latitude, double longitude, Double speedKph, Integer battery,
                                   boolean approximate, Instant recordedAt) {}

    public record PresenceMessage(UUID userId, String displayName, boolean online, Instant lastSeenAt) {}

    public record PrivacyResponse(PrivacyMode privacyMode, boolean invisibleMode) {}
    public record UpdatePrivacyRequest(@NotNull PrivacyMode privacyMode, boolean invisibleMode) {}

    public record CreateGeofenceRequest(@NotNull UUID targetUserId, @NotBlank String name,
                                        @Min(-90) @Max(90) double centerLat,
                                        @Min(-180) @Max(180) double centerLng,
                                        @Positive double radiusMeters,
                                        @NotNull GeofenceEventType eventType) {}

    public record GeofenceResponse(UUID id, UUID targetUserId, String targetDisplayName, String name,
                                   double centerLat, double centerLng, double radiusMeters,
                                   GeofenceEventType eventType, boolean active, Instant lastTriggeredAt) {}

    public record GeofenceAlert(UUID geofenceId, UUID targetUserId, String geofenceName, String eventType, Instant triggeredAt) {}
}
