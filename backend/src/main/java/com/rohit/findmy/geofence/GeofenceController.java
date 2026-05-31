package com.rohit.findmy.geofence;

import com.rohit.findmy.controller.BaseController;
import com.rohit.findmy.dto.Dtos.*;
import com.rohit.findmy.user.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/geofences")
public class GeofenceController extends BaseController {
    private final GeofenceService service;
    public GeofenceController(UserService userService, GeofenceService service) {
        super(userService);
        this.service = service;
    }

    @GetMapping
    public List<GeofenceResponse> mine(Authentication auth) { return service.mine(current(auth)); }

    @PostMapping
    public GeofenceResponse create(Authentication auth, @Valid @RequestBody CreateGeofenceRequest req) {
        return service.create(current(auth), req);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(Authentication auth, @PathVariable UUID id) {
        service.delete(current(auth), id);
        return new MessageResponse("Geofence deleted");
    }
}
