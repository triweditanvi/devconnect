package com.devconnect.devconnect.service;

import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OnlineStatusScheduler {

    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private static final int STALE_MINUTES = 5;

    @Scheduled(fixedRate = 60000) // runs every 60 seconds
    public void markInactiveUsersOffline() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(STALE_MINUTES);
        List<User> onlineUsers = userRepository.findAll().stream()
                .filter(User::isOnline)
                .filter(u -> u.getLastActiveAt() == null || u.getLastActiveAt().isBefore(cutoff))
                .toList();

        for (User user : onlineUsers) {
            user.setOnline(false);
            userRepository.save(user);
            messagingTemplate.convertAndSend("/topic/status", (Object) Map.of(
                "userId", user.getId(),
                "online", false
            ));
        }
    }
}