package com.techpg.cpbackend.controller;

import com.techpg.cpbackend.entity.User;
import com.techpg.cpbackend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(Authentication authentication) {
        // In a real app, the principal would be the user ID from the JWT
        // For now, we use the dummy ID set in the filter
        UUID userId = UUID.fromString((String) authentication.getPrincipal());
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @PatchMapping("/update")
    public ResponseEntity<User> updateUser(Authentication authentication, @RequestBody Map<String, String> updates) {
        UUID userId = UUID.fromString((String) authentication.getPrincipal());
        return ResponseEntity.ok(userService.updateUser(
                userId,
                updates.get("name"),
                updates.get("avatarUrl"),
                updates.get("phoneModel"),
                updates.get("osVersion"),
                updates.get("platform")));
    }
}
