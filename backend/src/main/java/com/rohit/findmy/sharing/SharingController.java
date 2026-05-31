package com.rohit.findmy.sharing;

import com.rohit.findmy.controller.BaseController;
import com.rohit.findmy.dto.Dtos.*;
import com.rohit.findmy.user.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sharing")
public class SharingController extends BaseController {
    private final SharingService service;
    public SharingController(UserService userService, SharingService service) {
        super(userService);
        this.service = service;
    }

    @PostMapping("/start")
    public SharingResponse start(Authentication auth, @Valid @RequestBody StartSharingRequest req) {
        return service.start(current(auth), req.targetUserId(), req.duration(), req.exact());
    }

    @DeleteMapping("/{targetUserId}/stop")
    public MessageResponse stop(Authentication auth, @PathVariable UUID targetUserId) {
        service.stop(current(auth), targetUserId);
        return new MessageResponse("Sharing stopped");
    }

    @GetMapping("/me")
    public List<SharingResponse> mine(Authentication auth) { return service.mine(current(auth)); }
}
