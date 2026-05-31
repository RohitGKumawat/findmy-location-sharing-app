package com.rohit.findmy.friend;

import com.rohit.findmy.controller.BaseController;
import com.rohit.findmy.dto.Dtos.*;
import com.rohit.findmy.user.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/friends")
public class FriendController extends BaseController {
    private final FriendService service;
    public FriendController(UserService userService, FriendService service) {
        super(userService);
        this.service = service;
    }

    @GetMapping
    public List<FriendResponse> friends(Authentication auth) { return service.accepted(current(auth)); }

    @GetMapping("/pending")
    public List<FriendResponse> pending(Authentication auth) { return service.pending(current(auth)); }

    @PostMapping("/invite")
    public FriendResponse invite(Authentication auth, @Valid @RequestBody InviteRequest req) {
        return service.invite(current(auth), req.email());
    }

    @PostMapping("/{id}/accept")
    public FriendResponse accept(Authentication auth, @PathVariable UUID id) { return service.accept(current(auth), id); }

    @PostMapping("/{id}/reject")
    public FriendResponse reject(Authentication auth, @PathVariable UUID id) { return service.reject(current(auth), id); }

    @PostMapping("/{userId}/block")
    public FriendResponse block(Authentication auth, @PathVariable UUID userId) { return service.block(current(auth), userId); }
}
