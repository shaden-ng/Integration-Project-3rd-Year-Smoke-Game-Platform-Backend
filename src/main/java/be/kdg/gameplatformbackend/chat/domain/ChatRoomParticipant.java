package be.kdg.gameplatformbackend.chat.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
public class ChatRoomParticipant {

    private final ChatRoomParticipantId id;
    private final ChatRoomId chatRoomId;
    private final PlayerId playerId;
    private final LocalDateTime joinedAt;
    private LocalDateTime leftAt;

    public ChatRoomParticipant(ChatRoomParticipantId id, ChatRoomId chatRoomId, PlayerId playerId, LocalDateTime joinedAt) {
        Assert.notNull(chatRoomId, "ChatRoomId cannot be null");
        Assert.notNull(playerId, "PlayerId cannot be null");

        this.id = id;
        this.chatRoomId = chatRoomId;
        this.playerId = playerId;
        this.joinedAt = joinedAt != null ? joinedAt : LocalDateTime.now();
        this.leftAt = null;
    }

    public ChatRoomParticipant(ChatRoomParticipantId id, ChatRoomId chatRoomId, PlayerId playerId,
                               LocalDateTime joinedAt, LocalDateTime leftAt) {
        this.id = id;
        this.chatRoomId = chatRoomId;
        this.playerId = playerId;
        this.joinedAt = joinedAt;
        this.leftAt = leftAt;
    }

    public static ChatRoomParticipant create(ChatRoomId chatRoomId, PlayerId playerId) {
        return new ChatRoomParticipant(
                new ChatRoomParticipantId(UUID.randomUUID()),
                chatRoomId,
                playerId,
                LocalDateTime.now()
        );
    }

    public boolean isActive() {
        return leftAt == null;
    }

    public void leave() {
        if (this.leftAt == null) {
            this.leftAt = LocalDateTime.now();
        }
    }
}
