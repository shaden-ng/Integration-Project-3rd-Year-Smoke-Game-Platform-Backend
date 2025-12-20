package be.kdg.gameplatformbackend.chat.infrastructure.message.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.*;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "messages")
public class JpaMessageEntity {
    @Id
    private UUID id;

    @Column(name = "chat_room_id", nullable = false)
    private UUID chatRoomId;

    @Column(name = "sender_id")
    private UUID senderId;

    @Column(nullable = false)
    private String senderUsername;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private boolean systemMessage;

    protected JpaMessageEntity() {
    }

    public static JpaMessageEntity from(Message message) {
        JpaMessageEntity entity = new JpaMessageEntity();
        entity.id = message.getId().id();
        entity.chatRoomId = message.getChatRoomId().id();
        entity.senderId = message.getSenderId() != null ? message.getSenderId().id() : null;
        entity.senderUsername = message.getSenderUsername();
        entity.content = message.getContent();
        entity.timestamp = message.getTimestamp();
        entity.systemMessage = message.isSystemMessage();
        return entity;
    }

    public Message toDomain() {
        PlayerId playerId = senderId != null ? new PlayerId(senderId) : null;
        
        return new Message(
                new MessageId(id),
                new ChatRoomId(chatRoomId),
                playerId,
                senderUsername,
                content,
                timestamp,
                systemMessage
        );
    }

}