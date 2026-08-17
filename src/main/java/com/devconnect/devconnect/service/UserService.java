package com.devconnect.devconnect.service;

import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SimpMessagingTemplate messagingTemplate;

    public User registerUser(String username, String email, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));

        return userRepository.save(user);
    }

    public User loginUser(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        updatePresence(user.getId(), true, System.currentTimeMillis());
        return userRepository.findById(user.getId()).orElseThrow();
    }

    public void logoutUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.isOnline()) {
            user.setOnline(false);
            user.setPresenceTs(System.currentTimeMillis());
            userRepository.save(user);
            messagingTemplate.convertAndSend("/topic/status", (Object) Map.of(
                    "userId", user.getId(),
                    "online", false
            ));
        }
    }

    public void updatePresence(Long userId, boolean online, long clientTs) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (online) {
            boolean changed = !user.isOnline();
            user.setOnline(true);
            user.setLastActiveAt(LocalDateTime.now());
            user.setPresenceTs(clientTs);
            userRepository.save(user);
            if (changed) {
                messagingTemplate.convertAndSend("/topic/status", (Object) Map.of(
                        "userId", user.getId(),
                        "online", true
                ));
            }
        } else {
            Long prevTs = user.getPresenceTs();
            if (prevTs != null && clientTs <= prevTs) {
                return;
            }
            if (!user.isOnline()) {
                user.setPresenceTs(clientTs);
                userRepository.save(user);
                return;
            }
            user.setOnline(false);
            user.setPresenceTs(clientTs);
            userRepository.save(user);
            messagingTemplate.convertAndSend("/topic/status", (Object) Map.of(
                    "userId", user.getId(),
                    "online", false
            ));
        }
    }

    public void heartbeat(Long userId, long clientTs) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        boolean wasOffline = !user.isOnline();
        user.setOnline(true);
        user.setLastActiveAt(LocalDateTime.now());
        user.setPresenceTs(clientTs);
        userRepository.save(user);

        if (wasOffline) {
            messagingTemplate.convertAndSend("/topic/status", (Object) Map.of(
                "userId", userId,
                "online", true
            ));
        }
    }
public User updateProfile(Long userId, String newUsername, String newEmail, String newPhone, String newBio, String newSkills) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

    if (!user.getUsername().equals(newUsername) && userRepository.existsByUsername(newUsername)) {
        throw new IllegalArgumentException("Username is already taken");
    }
    if (!user.getEmail().equals(newEmail) && userRepository.existsByEmail(newEmail)) {
        throw new IllegalArgumentException("Email is already registered");
    }

    user.setUsername(newUsername);
    user.setEmail(newEmail);
    user.setPhone(newPhone == null ? null : newPhone.trim());
    user.setBio(newBio == null ? null : newBio.trim());
    user.setSkills(newSkills == null ? null : newSkills.trim());
    return userRepository.save(user);
}


public void changePassword(Long userId, String currentPassword, String newPassword) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
        throw new IllegalArgumentException("Current password is incorrect");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);
}
}