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

    private final List<PlayerId> participantIds;
    private final LocalDateTime createdAt;
    private LocalDateTime closedAt;

    public ChatRoom(ChatRoomId id, ChatRoomType type, LobbyId lobbyId, ConversationId conversationId, List<PlayerId> participants) {
        this.id = id;
        this.type = type;
        this.lobbyId = lobbyId;
        this.conversationId = conversationId;
        this.participantIds = new ArrayList<>(participants);
        this.createdAt = LocalDateTime.now();

        validateContext();
    }

    public ChatRoom(ChatRoomId id, ChatRoomType type, LobbyId lobbyId, ConversationId conversationId,
                    List<PlayerId> participantIds, LocalDateTime createdAt, LocalDateTime closedAt) {
        this.id = id;
        this.type = type;
        this.lobbyId = lobbyId;
        this.conversationId = conversationId;
        this.participantIds = new ArrayList<>(participantIds);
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

    private void validateContext() {
        if (type == ChatRoomType.PRIVATE) {
            if (conversationId == null) {
                throw new IllegalArgumentException("Private chats must have conversationId");
            }
            if (participantIds.size() != 2) {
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

    public List<PlayerId> getParticipantIds() {
        return Collections.unmodifiableList(participantIds);
    }

}