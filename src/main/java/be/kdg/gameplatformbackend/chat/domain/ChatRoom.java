package be.kdg.gameplatformbackend.chat.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;


@AggregateRoot
@Getter
public class ChatRoom {

    @Identity
    private final ChatRoomId id;
    private final ChatRoomType type;

    private final LobbyId lobbyId;
    private final ConversationId conversationId;

    private final List<ChatRoomParticipant> participants;
    private final LocalDateTime createdAt;
    private LocalDateTime closedAt;

    public ChatRoom(ChatRoomId id, ChatRoomType type, LobbyId lobbyId, ConversationId conversationId, List<PlayerId> playerIds) {
        this.id = id;
        this.type = type;
        this.lobbyId = lobbyId;
        this.conversationId = conversationId;
        this.createdAt = LocalDateTime.now();
        this.participants = new ArrayList<>();

        for (PlayerId playerId : playerIds) {
            this.participants.add(ChatRoomParticipant.create(id, playerId));
        }

        validateContext();
    }

    public ChatRoom(ChatRoomId id, ChatRoomType type, LobbyId lobbyId, ConversationId conversationId,
                    List<ChatRoomParticipant> participants, LocalDateTime createdAt, LocalDateTime closedAt) {
        this.id = id;
        this.type = type;
        this.lobbyId = lobbyId;
        this.conversationId = conversationId;
        this.participants = new ArrayList<>(participants);
        this.createdAt = createdAt;
        this.closedAt = closedAt;
    }

    public static ChatRoom createLobbyChat(LobbyId lobbyId, List<PlayerId> participants) {
        Assert.notNull(lobbyId, "LobbyId cannot be null for lobby chat");
        Assert.notEmpty(participants, "Participants cannot be empty");
        return new ChatRoom(new ChatRoomId(UUID.randomUUID()),ChatRoomType.LOBBY, lobbyId, null, participants);
    }

    public static ChatRoom createMatchChat(LobbyId lobbyId, List<PlayerId> participants) {
        Assert.notNull(lobbyId, "LobbyId cannot be null for match chat");
        Assert.notEmpty(participants, "Participants cannot be empty");
        return new ChatRoom(new ChatRoomId(UUID.randomUUID()),ChatRoomType.MATCH, lobbyId, null, participants);
    }

    public static ChatRoom createPrivateChat(PlayerId player1, PlayerId player2) {
        Assert.notNull(player1, "Player1 cannot be null");
        Assert.notNull(player2, "Player2 cannot be null");
        ConversationId convId = ConversationId.between(player1, player2);
        return new ChatRoom(new ChatRoomId(UUID.randomUUID()), ChatRoomType.PRIVATE, null, convId, List.of(player1, player2));
    }

    public void addParticipant(PlayerId playerId) {

        boolean alreadyActive = participants.stream()
                .anyMatch(p -> p.getPlayerId().equals(playerId) && p.isActive());

        if (!alreadyActive) {
            participants.add(ChatRoomParticipant.create(this.id, playerId));
        }
    }

    public void removeParticipant(PlayerId playerId) {
        participants.stream()
                .filter(p -> p.getPlayerId().equals(playerId) && p.isActive())
                .forEach(ChatRoomParticipant::leave);
    }

    public boolean canUserSendMessage(PlayerId playerId) {
        boolean isActiveParticipant = participants.stream()
                .anyMatch(p -> p.getPlayerId().equals(playerId) && p.isActive());
        return isActiveParticipant && !isClosed();
    }

    private void validateContext() {
        if (type == ChatRoomType.PRIVATE) {
            if (conversationId == null) {
                throw new IllegalArgumentException("Private chats must have conversationId");
            }
            if (participants.size() != 2) {
                throw new IllegalArgumentException("Private chats must have exactly 2 participants");
            }
        } else if (type == ChatRoomType.LOBBY || type == ChatRoomType.MATCH) {
            if (lobbyId == null) {
                throw new IllegalArgumentException("Lobby/Match chats must have lobbyId");
            }
        }
    }

    public boolean isClosed() {
        return closedAt != null;
    }

    public void close() {
        this.closedAt = LocalDateTime.now();
    }

    public List<ChatRoomParticipant> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    public List<PlayerId> getParticipantIds() {
        return participants.stream()
                .filter(ChatRoomParticipant::isActive)
                .map(ChatRoomParticipant::getPlayerId)
                .toList();
    }

}