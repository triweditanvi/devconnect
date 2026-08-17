package com.devconnect.devconnect.controller;

import com.devconnect.devconnect.model.Group;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;
    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping("/create")
    public ResponseEntity<?> createGroup(@RequestBody Map<String, Object> request) {
        try {
            String name = request.get("name").toString();
            Long creatorId = Long.valueOf(request.get("creatorId").toString());

            @SuppressWarnings("unchecked")
            List<Integer> rawMemberIds = (List<Integer>) request.get("memberIds");
            List<Long> memberIds = rawMemberIds.stream().map(Long::valueOf).toList();

            Group group = groupService.createGroup(name, creatorId, memberIds);
messagingTemplate.convertAndSend("/topic/groups", (Object) Map.of(
    "action", "created",
    "id", group.getId(),
    "name", group.getName()
));
            return ResponseEntity.ok(Map.of(
                "id", group.getId(),
                "name", group.getName(),
                "createdBy", group.getCreatedBy().getUsername()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my-groups")
    public List<Map<String, Object>> getMyGroups(@RequestParam Long userId) {
        return groupService.getGroupsForUser(userId).stream()
                .map(g -> Map.<String, Object>of(
                        "id", g.getId(),
                        "name", g.getName()
                ))
                .collect(Collectors.toList());
    }

    @GetMapping("/all")
    public List<Map<String, Object>> getAllGroups() {
        return groupService.getAllGroups().stream()
                .map(g -> Map.<String, Object>of(
                        "id", g.getId(),
                        "name", g.getName(),
                        "memberCount", groupService.getMemberCount(g.getId())
                ))
                .collect(Collectors.toList());
    }

    @PostMapping("/join")
    public ResponseEntity<?> joinGroup(@RequestBody Map<String, Long> request) {
        try {
            Long userId = request.get("userId");
            Long groupId = request.get("groupId");
            groupService.joinGroup(userId, groupId);
            return ResponseEntity.ok(Map.of("message", "Joined group successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroup(@PathVariable Long groupId) {
        try {
            Group group = groupService.getGroupById(groupId);
            return ResponseEntity.ok(Map.of(
                    "id", group.getId(),
                    "name", group.getName(),
                    "createdBy", group.getCreatedBy().getUsername()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{groupId}/members")
    public List<Map<String, Object>> getMembers(@PathVariable Long groupId) {
        return groupService.getGroupMembers(groupId).stream()
                .map(u -> Map.<String, Object>of(
                        "id", u.getId(),
                        "username", u.getUsername(),
                        "online", u.isOnline()
                ))
                .collect(Collectors.toList());
    }
    @PostMapping("/leave")
public ResponseEntity<?> leaveGroup(@RequestBody Map<String, Long> request) {
    try {
        groupService.leaveGroup(request.get("userId"), request.get("groupId"));
        return ResponseEntity.ok(Map.of("message", "Left group"));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
}