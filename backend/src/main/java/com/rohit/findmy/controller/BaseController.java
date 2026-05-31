package com.rohit.findmy.controller;

import com.rohit.findmy.common.ApiException;
import com.rohit.findmy.security.UserPrincipal;
import com.rohit.findmy.user.AppUser;
import com.rohit.findmy.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

public abstract class BaseController {
    protected final UserService userService;
    protected BaseController(UserService userService) { this.userService = userService; }

    protected AppUser current(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return userService.byId(principal.getId());
    }
}
