package com.devconnect.devconnect.controller;

import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            User user = userService.registerUser(
                request.get("username"),
                request.get("email"),
                request.get("password")
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "User registered successfully",
                "userId", user.getId(),
                "username", user.getUsername()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "error", e.getMessage()
            ));
        }
    }
    @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
    try {
        User user = userService.loginUser(
            request.get("username"),
            request.get("password")
        );

        return ResponseEntity.ok(Map.of(
            "message", "Login successful",
            "userId", user.getId(),
            "username", user.getUsername()
        ));

    } catch (IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
            "error", e.getMessage()
        ));
    }
}
@PostMapping("/logout")
public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
    try {
        Long userId = Long.valueOf(request.get("userId"));
        userService.logoutUser(userId);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", "Logout failed"));
    }
}
@PostMapping("/presence")
public ResponseEntity<?> updatePresence(@RequestBody Map<String, Object> request) {
    try {
        Long userId = Long.valueOf(request.get("userId").toString());
        boolean online = Boolean.parseBoolean(request.get("online").toString());
        long at = request.get("at") == null ? System.currentTimeMillis()
                : Long.parseLong(request.get("at").toString());
        userService.updatePresence(userId, online, at);
        return ResponseEntity.ok(Map.of("message", "Presence updated"));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", "Presence update failed"));
    }
}
@PostMapping("/heartbeat")
public ResponseEntity<?> heartbeat(@RequestBody Map<String, Object> request) {
    try {
        Long userId = Long.valueOf(request.get("userId").toString());
        long at = request.get("at") == null ? System.currentTimeMillis()
                : Long.parseLong(request.get("at").toString());
        userService.heartbeat(userId, at);
        return ResponseEntity.ok().build();
    } catch (Exception e) {
        return ResponseEntity.badRequest().build();
    }
}
}