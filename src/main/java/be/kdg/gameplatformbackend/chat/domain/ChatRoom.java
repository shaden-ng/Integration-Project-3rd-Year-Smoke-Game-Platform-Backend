package be.kdg.gameplatformbackend.chat.domain;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Table(name = "chat_rooms")
public class ChatRoom {
    @EmbeddedId
    private ChatRoomId id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChatRoomType type;

    @Column(nullable = false)
    private UUID contextId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "chat_room_participants", joinColumns = @JoinColumn(name = "chat_room_id"))
    @Column(name = "player_id")
    private List<UUID> participantIds = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime closedAt;

    protected ChatRoom() {
    }

    public ChatRoom(ChatRoomType type, UUID contextId, List<UUID> initialParticipants) {
        this.id = new ChatRoomId();
        this.type = type;
        this.contextId = contextId;
        this.participantIds = new ArrayList<>(initialParticipants);
        this.createdAt = LocalDateTime.now();
    }

    public void addParticipant(PlayerId playerId) {
        if (!participantIds.contains(playerId.id())) {
            participantIds.add(playerId.id());
        }
    }

    public void removeParticipant(PlayerId playerId) {
        participantIds.remove(playerId.id());
    }

    public boolean canUserSendMessage(PlayerId playerId) {
        return participantIds.contains(playerId.id()) && !isClosed();
    }

    public boolean isClosed() {
        return closedAt != null;
    }

    public void close() {
        this.closedAt = LocalDateTime.now();
    }

}