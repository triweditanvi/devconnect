package com.devconnect.devconnect.repository;

import com.devconnect.devconnect.model.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    List<GroupMember> findByGroupId(Long groupId);

    List<GroupMember> findByUserId(Long userId);

    Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);

    boolean existsByGroupIdAndUserId(Long groupId, Long userId);

    long countByGroupId(Long groupId);

    @Query("SELECT gm.group.id, COUNT(m.id) FROM GroupMember gm " +
           "JOIN Message m ON m.group.id = gm.group.id " +
           "WHERE gm.user.id = :userId AND m.sender.id <> :userId " +
           "AND m.id > COALESCE(gm.lastReadMessageId, 0L) " +
           "GROUP BY gm.group.id")
    List<Object[]> countUnreadByGroup(@Param("userId") Long userId);
}