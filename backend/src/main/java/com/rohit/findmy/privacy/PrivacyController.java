package com.rohit.findmy.privacy;

import com.rohit.findmy.controller.BaseController;
import com.rohit.findmy.dto.Dtos.*;
import com.rohit.findmy.user.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/privacy")
public class PrivacyController extends BaseController {
    private final UserRepository users;
    public PrivacyController(UserService userService, UserRepository users) {
        super(userService);
        this.users = users;
    }

    @GetMapping
    public PrivacyResponse get(Authentication auth) {
        AppUser user = current(auth);
        return new PrivacyResponse(user.getPrivacyMode(), user.isInvisibleMode());
    }

    @PutMapping
    public PrivacyResponse update(Authentication auth, @Valid @RequestBody UpdatePrivacyRequest req) {
        AppUser user = current(auth);
        user.setPrivacyMode(req.privacyMode());
        user.setInvisibleMode(req.invisibleMode());
        users.save(user);
        return new PrivacyResponse(user.getPrivacyMode(), user.isInvisibleMode());
    }
}
