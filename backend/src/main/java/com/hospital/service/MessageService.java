package com.hospital.service;

import com.hospital.dto.ConversationDTO;
import com.hospital.dto.MessageDTO;
import com.hospital.dto.MessageRequest;
import com.hospital.entity.Message;
import com.hospital.entity.User;
import com.hospital.exception.ForbiddenException;
import com.hospital.repository.MessageRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public MessageDTO sendMessage(Long senderId, MessageRequest request) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        Message message = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .appointmentId(request.getAppointmentId())
                .content(request.getContent())
                .build();

        MessageDTO dto = toDTO(messageRepository.save(message));
        messagingTemplate.convertAndSend("/topic/chat/" + request.getReceiverId(), dto);
        return dto;
    }

    public List<MessageDTO> getConversation(Long userId, Long otherUserId) {
        return messageRepository.findConversation(userId, otherUserId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ConversationDTO> getConversations(Long userId) {
        List<Long> partnerIds = messageRepository.findConversationPartnerIds(userId);

        return partnerIds.stream().map(partnerId -> {
            User partner = userRepository.findById(partnerId).orElse(null);
            if (partner == null)
                return null;

            List<Message> msgs = messageRepository.findConversation(userId, partnerId);
            Message lastMsg = msgs.isEmpty() ? null : msgs.get(msgs.size() - 1);

            long unread = msgs.stream()
                    .filter(m -> m.getReceiver().getId().equals(userId) && !m.getIsRead())
                    .count();

            return ConversationDTO.builder()
                    .userId(partner.getId())
                    .userName(partner.getEmail())
                    .userRole(partner.getRole().name())
                    .lastMessage(lastMsg != null ? lastMsg.getContent() : "")
                    .lastMessageTime(lastMsg != null ? lastMsg.getCreatedAt() : null)
                    .unreadCount(unread)
                    .build();
        }).filter(c -> c != null).collect(Collectors.toList());
    }

    @Transactional
    public void markAsRead(Long messageId, Long currentUserId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        if (!message.getReceiver().getId().equals(currentUserId)) {
            throw new ForbiddenException("You can only mark messages addressed to you as read");
        }
        message.setIsRead(true);
        messageRepository.save(message);
    }

    @Transactional
    public void markConversationAsRead(Long userId, Long otherUserId) {
        List<Message> msgs = messageRepository.findConversation(userId, otherUserId);
        msgs.stream()
                .filter(m -> m.getReceiver().getId().equals(userId) && !m.getIsRead())
                .forEach(m -> {
                    m.setIsRead(true);
                    messageRepository.save(m);
                });
    }

    private MessageDTO toDTO(Message m) {
        return MessageDTO.builder()
                .id(m.getId())
                .senderId(m.getSender().getId())
                .senderName(m.getSender().getEmail())
                .senderRole(m.getSender().getRole().name())
                .receiverId(m.getReceiver().getId())
                .receiverName(m.getReceiver().getEmail())
                .appointmentId(m.getAppointmentId())
                .content(m.getContent())
                .isRead(m.getIsRead())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
