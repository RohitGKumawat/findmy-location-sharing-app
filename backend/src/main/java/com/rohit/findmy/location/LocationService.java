package com.rohit.findmy.location;

import com.rohit.findmy.common.ApiException;
import com.rohit.findmy.domain.PrivacyMode;
import com.rohit.findmy.dto.Dtos.LocationResponse;
import com.rohit.findmy.dto.Dtos.LocationUpdateRequest;
import com.rohit.findmy.geofence.GeofenceService;
import com.rohit.findmy.sharing.SharingService;
import com.rohit.findmy.user.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.UUID;

@Service
public class LocationService {
    private final LocationPointRepository points;
    private final UserRepository users;
    private final UserService userService;
    private final SharingService sharingService;
    private final GeofenceService geofenceService;

    public LocationService(LocationPointRepository points, UserRepository users, UserService userService,
                           SharingService sharingService, @Lazy GeofenceService geofenceService) {
        this.points = points;
        this.users = users;
        this.userService = userService;
        this.sharingService = sharingService;
        this.geofenceService = geofenceService;
    }

    @Transactional
    public LocationResponse update(AppUser user, LocationUpdateRequest req) {
        boolean approximate = user.getPrivacyMode() == PrivacyMode.APPROXIMATE;
        double lat = approximate ? roundApprox(req.latitude()) : req.latitude();
        double lng = approximate ? roundApprox(req.longitude()) : req.longitude();
        Instant recordedAt = req.recordedAt() == null ? Instant.now() : req.recordedAt();

        LocationPoint p = new LocationPoint();
        p.setUser(user);
        p.setLatitude(lat);
        p.setLongitude(lng);
        p.setSpeedKph(req.speedKph());
        p.setBattery(req.battery());
        p.setApproximate(approximate);
        p.setRecordedAt(recordedAt);
        points.save(p);

        user.setLastLatitude(lat);
        user.setLastLongitude(lng);
        user.setLastSpeedKph(req.speedKph());
        user.setLastBattery(req.battery());
        user.setLastSeenAt(Instant.now());
        users.save(user);

        geofenceService.checkLocationTriggers(user, lat, lng);
        return raw(user, p);
    }

    @Transactional(readOnly = true)
    public LocationResponse latest(AppUser viewer, UUID userId) {
        AppUser owner = userService.byId(userId);
        if (owner.isInvisibleMode() && !viewer.getId().equals(owner.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "User is invisible");
        }
        if (!sharingService.canView(viewer, owner)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No active sharing session");
        }
        LocationPoint p = points.findTopByUserIdOrderByRecordedAtDesc(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No location found"));
        return forViewer(viewer, owner, p);
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> history(AppUser viewer, UUID userId, LocalDate date) {
        AppUser owner = userService.byId(userId);
        if (!sharingService.canView(viewer, owner)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No active sharing session");
        }
        Instant start = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        return points.findByUserIdAndRecordedAtBetweenOrderByRecordedAtAsc(userId, start, end)
                .stream().map(p -> forViewer(viewer, owner, p)).toList();
    }

    private LocationResponse forViewer(AppUser viewer, AppUser owner, LocationPoint p) {
        boolean exact = viewer.getId().equals(owner.getId())
                || (sharingService.exactAllowed(viewer, owner) && owner.getPrivacyMode() == PrivacyMode.EXACT);
        double lat = exact ? p.getLatitude() : roundApprox(p.getLatitude());
        double lng = exact ? p.getLongitude() : roundApprox(p.getLongitude());
        return new LocationResponse(owner.getId(), owner.getDisplayName(), owner.getAvatarUrl(),
                lat, lng, p.getSpeedKph(), p.getBattery(), !exact, p.getRecordedAt());
    }

    private LocationResponse raw(AppUser user, LocationPoint p) {
        return new LocationResponse(user.getId(), user.getDisplayName(), user.getAvatarUrl(),
                p.getLatitude(), p.getLongitude(), p.getSpeedKph(), p.getBattery(), p.isApproximate(), p.getRecordedAt());
    }

    private double roundApprox(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
