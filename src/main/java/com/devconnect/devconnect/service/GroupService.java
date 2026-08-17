package com.devconnect.devconnect.service;

import com.devconnect.devconnect.model.Group;
import com.devconnect.devconnect.model.GroupMember;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.GroupMemberRepository;
import com.devconnect.devconnect.repository.GroupRepository;
import com.devconnect.devconnect.repository.MessageRepository;
import com.devconnect.devconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.devconnect.devconnect.model.Message;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public Group createGroup(String name, Long creatorId, List<Long> memberIds) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new IllegalArgumentException("Creator not found"));

        Group group = new Group();
        group.setName(name);
        group.setCreatedBy(creator);
        Group savedGroup = groupRepository.save(group);

        // Add the creator as a member too
        addMember(savedGroup, creator);

        // Add all other invited members
        for (Long memberId : memberIds) {
            if (!memberId.equals(creatorId)) {
                User member = userRepository.findById(memberId)
                        .orElseThrow(() -> new IllegalArgumentException("User not found: " + memberId));
                addMember(savedGroup, member);
            }
        }
Message systemMsg = new Message();
systemMsg.setSender(creator);
systemMsg.setGroup(savedGroup);
systemMsg.setContent("SYSTEM::Group created by " + creator.getUsername());
messageRepository.save(systemMsg);
        return savedGroup;
    }

    private void addMember(Group group, User user) {
        if (!groupMemberRepository.existsByGroupIdAndUserId(group.getId(), user.getId())) {
            GroupMember member = new GroupMember();
            member.setGroup(group);
            member.setUser(user);
            groupMemberRepository.save(member);
        }
    }

    public List<Group> getGroupsForUser(Long userId) {
        List<GroupMember> memberships = groupMemberRepository.findByUserId(userId);
        return memberships.stream().map(GroupMember::getGroup).toList();
    }

    public List<User> getGroupMembers(Long groupId) {
        List<GroupMember> memberships = groupMemberRepository.findByGroupId(groupId);
        return memberships.stream().map(GroupMember::getUser).toList();
    }

    public boolean isMember(Long groupId, Long userId) {
        return groupMemberRepository.existsByGroupIdAndUserId(groupId, userId);
    }
    public Group getGroupById(Long groupId) {
    return groupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found"));
}

    public List<Group> getAllGroups() {
        return groupRepository.findAllByOrderByCreatedAtDesc();
    }

    public long getMemberCount(Long groupId) {
        return groupMemberRepository.countByGroupId(groupId);
    }

    public void joinGroup(Long userId, Long groupId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Group group = getGroupById(groupId);
        addMember(group, user);
    }

    public Map<Long, Long> getGroupUnreadCounts(Long userId) {
        List<Object[]> results = groupMemberRepository.countUnreadByGroup(userId);
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : results) {
            counts.put((Long) row[0], ((Number) row[1]).longValue());
        }
        return counts;
    }

    public void markGroupAsRead(Long userId, Long groupId) {
        GroupMember membership = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new IllegalArgumentException("You are not a member of this group"));
        Long maxId = messageRepository.findMaxIdByGroupId(groupId);
        membership.setLastReadMessageId(maxId);
        groupMemberRepository.save(membership);
    }
    @Transactional
public void leaveGroup(Long userId, Long groupId) {
    GroupMember membership = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
            .orElseThrow(() -> new IllegalArgumentException("You are not a member of this group"));
    groupMemberRepository.delete(membership);
}
}