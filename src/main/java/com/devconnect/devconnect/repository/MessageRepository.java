package com.devconnect.devconnect.repository;

import com.devconnect.devconnect.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE " +
           "(m.sender.id = :userA AND m.receiver.id = :userB) OR " +
           "(m.sender.id = :userB AND m.receiver.id = :userA) " +
           "ORDER BY m.sentAt ASC")
    List<Message> findConversation(@Param("userA") Long userA, @Param("userB") Long userB);
    @Query("SELECT m.sender.id, COUNT(m) FROM Message m " +
       "WHERE m.receiver.id = :userId AND m.read = false " +
       "GROUP BY m.sender.id")
List<Object[]> countUnreadBySender(@Param("userId") Long userId);

    @Query("SELECT m FROM Message m WHERE m.receiver.id = :receiverId " +
           "AND m.sender.id = :senderId AND m.read = false")
    List<Message> findUnreadMessages(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    @Query("SELECT DISTINCT CASE WHEN m.sender.id = :userId THEN m.receiver.id ELSE m.sender.id END " +
           "FROM Message m WHERE m.group IS NULL AND (m.sender.id = :userId OR m.receiver.id = :userId)")
    List<Long> findConversationPartnerIds(@Param("userId") Long userId);

    List<Message> findByGroupIdOrderBySentAtAsc(Long groupId);   
@Query("SELECT MAX(m.id) FROM Message m WHERE m.group.id = :groupId")
Long findMaxIdByGroupId(@Param("groupId") Long groupId);

@Modifying
@Transactional
@Query("DELETE FROM Message m WHERE (m.sender.id = :userA AND m.receiver.id = :userB) OR (m.sender.id = :userB AND m.receiver.id = :userA)")
void deleteConversation(@Param("userA") Long userA, @Param("userB") Long userB);
}

