package be.kdg.gameplatformbackend.chat.infrastructure.chatroom.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomParticipant;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomParticipantId;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Entity
@Table(name = "chat_room_participants")
public class JpaChatRoomParticipantEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID chatRoomId;

    @Column(nullable = false)
    private UUID playerId;

    @Column(nullable = false)
    private LocalDateTime joinedAt;

    private LocalDateTime leftAt;

    public JpaChatRoomParticipantEntity() {
    }

    public static JpaChatRoomParticipantEntity from(ChatRoomParticipant participant) {
        JpaChatRoomParticipantEntity entity = new JpaChatRoomParticipantEntity();
        entity.id = participant.getId().id();
        entity.chatRoomId = participant.getChatRoomId().id();
        entity.playerId = participant.getPlayerId().id();
        entity.joinedAt = participant.getJoinedAt();
        entity.leftAt = participant.getLeftAt();
        return entity;
    }

    public ChatRoomParticipant toDomain() {
        return new ChatRoomParticipant(
                new ChatRoomParticipantId(id),
                new ChatRoomId(chatRoomId),
                new PlayerId(playerId),
                joinedAt,
                leftAt
        );
    }

}
