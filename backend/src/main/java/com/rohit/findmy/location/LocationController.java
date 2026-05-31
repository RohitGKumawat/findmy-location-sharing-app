package com.rohit.findmy.location;

import com.rohit.findmy.controller.BaseController;
import com.rohit.findmy.dto.Dtos.*;
import com.rohit.findmy.user.AppUser;
import com.rohit.findmy.user.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/location")
public class LocationController extends BaseController {
    private final LocationService service;
    private final SimpMessagingTemplate messaging;

    public LocationController(UserService userService, LocationService service, SimpMessagingTemplate messaging) {
        super(userService);
        this.service = service;
        this.messaging = messaging;
    }

    @PostMapping
    public LocationResponse update(Authentication auth, @Valid @RequestBody LocationUpdateRequest req) {
        LocationResponse response = service.update(current(auth), req);
        messaging.convertAndSend("/topic/location/" + response.userId(), response);
        return response;
    }

    @GetMapping("/latest/{userId}")
    public LocationResponse latest(Authentication auth, @PathVariable UUID userId) {
        return service.latest(current(auth), userId);
    }

    @GetMapping("/history")
    public List<LocationResponse> history(Authentication auth,
                                          @RequestParam UUID userId,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.history(current(auth), userId, date);
    }

    @MessageMapping("/location.update")
    public void wsLocation(@Valid LocationUpdateRequest req, Principal principal) {
        AppUser user = userService.byEmail(principal.getName());
        LocationResponse response = service.update(user, req);
        messaging.convertAndSend("/topic/location/" + response.userId(), response);
    }

    @MessageMapping("/presence.heartbeat")
    public void heartbeat(Principal principal) {
        AppUser user = userService.byEmail(principal.getName());
        user.setLastSeenAt(Instant.now());
        messaging.convertAndSend("/topic/presence", new PresenceMessage(user.getId(), user.getDisplayName(), true, user.getLastSeenAt()));
    }
}
