package be.kdg.gameplatformbackend.chat.infrastructure.chatroom.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoom;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomType;
import be.kdg.gameplatformbackend.chat.domain.ConversationId;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "chat_room_participants", joinColumns = @JoinColumn(name = "chat_room_id"))
    @Column(name = "player_id")
    private List<UUID> participantIds = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime closedAt;


    public static JpaChatRoomEntity from(ChatRoom chatRoom) {
        JpaChatRoomEntity entity = new JpaChatRoomEntity();
        entity.id = chatRoom.getId().id();
        entity.type = chatRoom.getType();
        entity.lobbyId = chatRoom.getLobbyId() != null ? chatRoom.getLobbyId().id() : null;
        entity.participantIds = chatRoom.getParticipantIds().stream()
                .map(PlayerId::id)
                .toList();
        entity.conversationId = chatRoom.getConversationId() != null ? chatRoom.getConversationId().id() : null;
        entity.createdAt = chatRoom.getCreatedAt();
        entity.closedAt = chatRoom.getClosedAt();
        return entity;
    }

    public ChatRoom toDomain() {
        List<PlayerId> playerIds = participantIds.stream()
                .map(PlayerId::new)
                .toList();

        return new ChatRoom(
                new ChatRoomId(id),
                type,
                lobbyId != null ? new LobbyId(lobbyId) : null,
                conversationId != null ? new ConversationId(conversationId) : null,
                playerIds,
                createdAt,
                closedAt
        );
    }

}


