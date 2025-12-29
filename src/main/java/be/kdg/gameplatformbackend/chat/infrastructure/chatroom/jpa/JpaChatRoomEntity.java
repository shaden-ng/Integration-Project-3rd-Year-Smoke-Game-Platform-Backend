package be.kdg.gameplatformbackend.chat.infrastructure.chatroom.jpa;

import be.kdg.gameplatformbackend.chat.domain.ChatRoom;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomParticipant;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomType;
import be.kdg.gameplatformbackend.chat.domain.ConversationId;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "chat_rooms")
public class JpaChatRoomEntity {

    @Id
    private UUID id;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private ChatRoomType type;
    private UUID lobbyId;

    private UUID conversationId;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime closedAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "chatRoomId")
    private List<JpaChatRoomParticipantEntity> participants = new ArrayList<>();

    public static JpaChatRoomEntity from(ChatRoom chatRoom) {
        JpaChatRoomEntity entity = new JpaChatRoomEntity();
        entity.id = chatRoom.getId().id();
        entity.type = chatRoom.getType();
        entity.lobbyId = chatRoom.getLobbyId() != null ? chatRoom.getLobbyId().id() : null;
        entity.conversationId = chatRoom.getConversationId() != null ? chatRoom.getConversationId().id() : null;
        entity.createdAt = chatRoom.getCreatedAt();
        entity.closedAt = chatRoom.getClosedAt();
        entity.participants = chatRoom.getParticipants().stream()
                .map(JpaChatRoomParticipantEntity::from)
                .toList();
        return entity;
    }

    public ChatRoom toDomain() {
        List<ChatRoomParticipant> chatRoomParticipants = participants.stream()
                .map(JpaChatRoomParticipantEntity::toDomain)
                .toList();

        return new ChatRoom(
                new ChatRoomId(id),
                type,
                lobbyId != null ? new LobbyId(lobbyId) : null,
                conversationId != null ? new ConversationId(conversationId) : null,
                chatRoomParticipants,
                createdAt,
                closedAt
        );
    }

}


