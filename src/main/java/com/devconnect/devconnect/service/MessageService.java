package com.devconnect.devconnect.service;

import com.devconnect.devconnect.model.Group;
import java.util.HashMap;
import java.util.Map;
import com.devconnect.devconnect.model.Message;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.MessageRepository;
import com.devconnect.devconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final GroupService groupService;

    public Message sendMessage(Long senderId, Long receiverId, String content) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);

        return messageRepository.save(message);
    }

    public List<Message> getConversation(Long userA, Long userB) {
        return messageRepository.findConversation(userA, userB);
    }
public Message sendGroupMessage(Long senderId, Long groupId, String content) {
    if (!groupService.isMember(groupId, senderId)) {
        throw new IllegalArgumentException("You are not a member of this group");
    }

    User sender = userRepository.findById(senderId)
            .orElseThrow(() -> new IllegalArgumentException("Sender not found"));

    Group group = groupService.getGroupById(groupId);

    Message message = new Message();
    message.setSender(sender);
    message.setGroup(group);
    message.setContent(content);

    return messageRepository.save(message);
}

public List<Message> getGroupMessages(Long groupId) {
    return messageRepository.findByGroupIdOrderBySentAtAsc(groupId);
}
    public Map<Long, Long> getUnreadCounts(Long userId) {
    List<Object[]> results = messageRepository.countUnreadBySender(userId);
    Map<Long, Long> counts = new HashMap<>();
    for (Object[] row : results) {
        counts.put((Long) row[0], (Long) row[1]);
    }
    return counts;
}

public void markAsRead(Long receiverId, Long senderId) {
    List<Message> unread = messageRepository.findUnreadMessages(receiverId, senderId);
    for (Message m : unread) {
        m.setRead(true);
    }
    messageRepository.saveAll(unread);
}

public List<User> getConversationPartners(Long userId) {
    List<Long> ids = messageRepository.findConversationPartnerIds(userId);
    if (ids.isEmpty()) return List.of();
    return ids.stream()
            .map(userRepository::findById)
            .filter(java.util.Optional::isPresent)
            .map(java.util.Optional::get)
            .collect(Collectors.toList());
}
public void deleteConversation(Long userA, Long userB) {
    messageRepository.deleteConversation(userA, userB);
}
    
}