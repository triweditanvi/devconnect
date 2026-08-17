package com.devconnect.devconnect.controller;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import com.devconnect.devconnect.model.Message;
import com.devconnect.devconnect.service.GroupService;
import com.devconnect.devconnect.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.devconnect.devconnect.service.GroupService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final GroupService groupService;
    private final SimpMessagingTemplate messagingTemplate;
  

    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, Object> request) {
        try {
            Long senderId = Long.valueOf(request.get("senderId").toString());
            Long receiverId = Long.valueOf(request.get("receiverId").toString());
            String content = request.get("content").toString();

            Message message = messageService.sendMessage(senderId, receiverId, content);
            Map<String, Object> payload = Map.of(
    "id", message.getId(),
    "senderId", message.getSender().getId(),
    "senderUsername", message.getSender().getUsername(),
    "content", message.getContent(),
    "sentAt", message.getSentAt().toString()
);

// Create a consistent topic name regardless of who's "sender" vs "receiver"
Long minId = Math.min(senderId, receiverId);
Long maxId = Math.max(senderId, receiverId);
String topic = "/topic/messages/" + minId + "-" + maxId;

messagingTemplate.convertAndSend(topic, (Object) payload);

messagingTemplate.convertAndSend("/topic/unread/" + receiverId, (Object) Map.of(
    "senderId", senderId,
    "action", "increment"
));

            return ResponseEntity.ok(Map.of(
                "id", message.getId(),
                "content", message.getContent(),
                "sentAt", message.getSentAt().toString(),
                "senderId", message.getSender().getId()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/conversation")
    public List<Map<String, Object>> getConversation(
            @RequestParam Long userA,
            @RequestParam Long userB) {

        return messageService.getConversation(userA, userB).stream()
                .map(m -> Map.<String, Object>of(
                        "id", m.getId(),
                        "senderId", m.getSender().getId(),
                        "senderUsername", m.getSender().getUsername(),
                        "content", m.getContent(),
                        "sentAt", m.getSentAt().toString()
                ))
                .collect(Collectors.toList());
    }
    @GetMapping("/unread-counts")
public Map<Long, Long> getUnreadCounts(@RequestParam Long userId) {
    return messageService.getUnreadCounts(userId);
}

@GetMapping("/conversation-partners")
public List<Map<String, Object>> getConversationPartners(@RequestParam Long userId) {
    return messageService.getConversationPartners(userId).stream()
            .map(u -> Map.<String, Object>of(
                    "id", u.getId(),
                    "username", u.getUsername(),
                    "online", u.isOnline()
            ))
            .collect(Collectors.toList());
}

@PostMapping("/mark-read")
public ResponseEntity<?> markAsRead(@RequestBody Map<String, Long> request) {
    Long receiverId = request.get("receiverId");
    Long senderId = request.get("senderId");

    messageService.markAsRead(receiverId, senderId);

    messagingTemplate.convertAndSend("/topic/unread/" + receiverId, (Object) Map.of(
        "senderId", senderId,
        "action", "clear"
    ));

    return ResponseEntity.ok().build();
}
@PostMapping("/group/send")
public ResponseEntity<?> sendGroupMessage(@RequestBody Map<String, Object> request) {
    try {
        Long senderId = Long.valueOf(request.get("senderId").toString());
        Long groupId = Long.valueOf(request.get("groupId").toString());
        String content = request.get("content").toString();

        Message message = messageService.sendGroupMessage(senderId, groupId, content);

        Map<String, Object> payload = Map.of(
            "id", message.getId(),
            "senderId", message.getSender().getId(),
            "senderUsername", message.getSender().getUsername(),
            "content", message.getContent(),
            "sentAt", message.getSentAt().toString()
        );

        messagingTemplate.convertAndSend("/topic/group/" + groupId, (Object) payload);
        messagingTemplate.convertAndSend("/topic/group/unread/" + groupId, (Object) Map.of(
    "senderId", senderId,
    "action", "increment"
));

        return ResponseEntity.ok(payload);
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}

@GetMapping("/group/{groupId}")
public List<Map<String, Object>> getGroupMessages(@PathVariable Long groupId) {
    return messageService.getGroupMessages(groupId).stream()
            .map(m -> Map.<String, Object>of(
                    "id", m.getId(),
                    "senderId", m.getSender().getId(),
                    "senderUsername", m.getSender().getUsername(),
                    "content", m.getContent(),
                    "sentAt", m.getSentAt().toString()
            ))
            .collect(Collectors.toList());
}

@GetMapping("/group/unread-counts")
public Map<Long, Long> getGroupUnreadCounts(@RequestParam Long userId) {
    return groupService.getGroupUnreadCounts(userId);
}

@PostMapping("/group/mark-read")
public ResponseEntity<?> markGroupAsRead(@RequestBody Map<String, Long> request) {
    try {
        Long userId = request.get("userId");
        Long groupId = request.get("groupId");

        groupService.markGroupAsRead(userId, groupId);

        messagingTemplate.convertAndSend("/topic/group/unread/" + groupId, (Object) Map.of(
            "userId", userId,
            "action", "clear"
        ));

        return ResponseEntity.ok().build();
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
@DeleteMapping("/conversation")
public ResponseEntity<?> deleteConversation(@RequestParam Long userA, @RequestParam Long userB) {
    messageService.deleteConversation(userA, userB);
    return ResponseEntity.ok().build();
}

}