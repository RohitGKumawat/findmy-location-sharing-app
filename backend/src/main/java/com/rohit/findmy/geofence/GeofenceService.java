package com.rohit.findmy.geofence;

import com.rohit.findmy.common.ApiException;
import com.rohit.findmy.domain.GeofenceEventType;
import com.rohit.findmy.dto.Dtos.CreateGeofenceRequest;
import com.rohit.findmy.dto.Dtos.GeofenceAlert;
import com.rohit.findmy.dto.Dtos.GeofenceResponse;
import com.rohit.findmy.friend.FriendService;
import com.rohit.findmy.user.*;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class GeofenceService {
    private final GeofenceRepository geofences;
    private final UserService userService;
    private final FriendService friendService;
    private final SimpMessagingTemplate messaging;

    public GeofenceService(GeofenceRepository geofences, UserService userService, FriendService friendService, SimpMessagingTemplate messaging) {
        this.geofences = geofences;
        this.userService = userService;
        this.friendService = friendService;
        this.messaging = messaging;
    }

    @Transactional(readOnly = true)
    public List<GeofenceResponse> mine(AppUser owner) {
        return geofences.findByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream().map(this::response).toList();
    }

    @Transactional
    public GeofenceResponse create(AppUser owner, CreateGeofenceRequest req) {
        AppUser target = userService.byId(req.targetUserId());
        if (!friendService.accepted(owner.getId(), target.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only create alerts for accepted friends");
        }
        Geofence g = new Geofence();
        g.setOwner(owner);
        g.setTargetUser(target);
        g.setName(req.name());
        g.setCenterLat(req.centerLat());
        g.setCenterLng(req.centerLng());
        g.setRadiusMeters(req.radiusMeters());
        g.setEventType(req.eventType());
        geofences.save(g);
        return response(g);
    }

    @Transactional
    public void delete(AppUser owner, UUID id) {
        Geofence g = geofences.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Geofence not found"));
        if (!g.getOwner().getId().equals(owner.getId())) throw new ApiException(HttpStatus.FORBIDDEN, "Not your geofence");
        geofences.delete(g);
    }

    @Transactional
    public void checkLocationTriggers(AppUser target, double lat, double lng) {
        for (Geofence g : geofences.findByTargetUserIdAndActiveTrue(target.getId())) {
            boolean inside = distanceMeters(lat, lng, g.getCenterLat(), g.getCenterLng()) <= g.getRadiusMeters();
            boolean triggered = (g.getEventType() == GeofenceEventType.ARRIVE && inside && !g.isInsideLastCheck())
                    || (g.getEventType() == GeofenceEventType.LEAVE && !inside && g.isInsideLastCheck());
            g.setInsideLastCheck(inside);
            if (triggered) {
                g.setLastTriggeredAt(Instant.now());
                messaging.convertAndSend("/topic/geofence/" + g.getOwner().getId(),
                        new GeofenceAlert(g.getId(), target.getId(), g.getName(), g.getEventType().name(), Instant.now()));
            }
        }
    }

    private GeofenceResponse response(Geofence g) {
        return new GeofenceResponse(g.getId(), g.getTargetUser().getId(), g.getTargetUser().getDisplayName(),
                g.getName(), g.getCenterLat(), g.getCenterLng(), g.getRadiusMeters(),
                g.getEventType(), g.isActive(), g.getLastTriggeredAt());
    }

    private double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * (2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
    }
}
