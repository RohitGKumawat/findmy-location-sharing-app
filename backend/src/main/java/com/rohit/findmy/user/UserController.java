package com.rohit.findmy.user;

import com.rohit.findmy.controller.BaseController;
import com.rohit.findmy.dto.Dtos.UserSummary;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController extends BaseController {
    public UserController(UserService userService) { super(userService); }

    @GetMapping("/me")
    public UserSummary me(Authentication auth) { return userService.summary(current(auth)); }
}
