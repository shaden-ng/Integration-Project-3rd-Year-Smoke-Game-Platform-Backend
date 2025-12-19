package be.kdg.gameplatformbackend.chat.domain;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import jakarta.persistence.*;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@AggregateRoot
@Getter
public class ChatRoom {

    @Identity
    private final ChatRoomId id;
    private final ChatRoomType type;

    private final List<PlayerId> participantIds;
    private final LocalDateTime createdAt;
    private LocalDateTime closedAt;

    public ChatRoom(final ChatRoomId id, final ChatRoomType type, List<PlayerId> participants) {
        this.id = id;
        this.type = type;
        this.participantIds = new ArrayList<>(participants);
        this.createdAt = LocalDateTime.now();
    }

    public void addParticipant(PlayerId playerId) {
        if (!participantIds.contains(playerId)) {
            participantIds.add(playerId);
        }
    }

    public void removeParticipant(PlayerId playerId) {
        participantIds.remove(playerId);
    }

    public boolean canUserSendMessage(PlayerId playerId) {
        return participantIds.contains(playerId) && !isClosed();
    }

    public boolean isClosed() {
        return closedAt != null;
    }

    public void close() {
        this.closedAt = LocalDateTime.now();
    }

}