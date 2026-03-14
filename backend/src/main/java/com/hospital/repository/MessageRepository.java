package com.hospital.repository;

import com.hospital.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE (m.sender.id = :userId AND m.receiver.id = :otherUserId) " +
            "OR (m.sender.id = :otherUserId AND m.receiver.id = :userId) ORDER BY m.createdAt ASC")
    List<Message> findConversation(Long userId, Long otherUserId);

    @Query("SELECT DISTINCT CASE WHEN m.sender.id = :userId THEN m.receiver.id ELSE m.sender.id END " +
            "FROM Message m WHERE m.sender.id = :userId OR m.receiver.id = :userId")
    List<Long> findConversationPartnerIds(Long userId);

    long countByReceiverIdAndIsReadFalse(Long receiverId);
}
