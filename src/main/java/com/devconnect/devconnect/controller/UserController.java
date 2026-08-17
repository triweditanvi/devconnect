package com.devconnect.devconnect.controller;

import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.UserRepository;
import com.devconnect.devconnect.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    @GetMapping
    public List<Map<String, Object>> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> Map.<String, Object>of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "online", user.isOnline()
                ))
                .collect(Collectors.toList());
    }
@GetMapping("/{id}")
public ResponseEntity<?> getUserProfile(@PathVariable Long id) {
    return userRepository.findById(id)
            .map(user -> ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "phone", user.getPhone() == null ? "" : user.getPhone(),
                "bio", user.getBio() == null ? "" : user.getBio(),
                "skills", user.getSkills() == null ? "" : user.getSkills(),
                "createdAt", user.getCreatedAt().toString(),
                "online", user.isOnline()
            )))
            .orElse(ResponseEntity.notFound().build());
}
@PutMapping("/{id}")
public ResponseEntity<?> updateProfile(@PathVariable Long id, @RequestBody Map<String, String> request) {
    try {
        User user = userService.updateProfile(
            id,
            request.get("username"),
            request.get("email"),
            request.get("phone"),
            request.get("bio"),
            request.get("skills")
        );
        return ResponseEntity.ok(Map.of(
            "id", user.getId(),
            "username", user.getUsername(),
            "email", user.getEmail(),
            "phone", user.getPhone() == null ? "" : user.getPhone(),
            "bio", user.getBio() == null ? "" : user.getBio(),
            "skills", user.getSkills() == null ? "" : user.getSkills()
        ));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}

@PostMapping("/{id}/change-password")
public ResponseEntity<?> changePassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
    try {
        userService.changePassword(id, request.get("currentPassword"), request.get("newPassword"));
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}

}