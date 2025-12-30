package be.kdg.gameplatformbackend.unit;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoom;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomType;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ChatRoomTest {

    private LobbyId lobbyId;
    private PlayerId player1;
    private PlayerId player2;
    private PlayerId player3;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        player1 = new PlayerId(UUID.randomUUID());
        player2 = new PlayerId(UUID.randomUUID());
        player3 = new PlayerId(UUID.randomUUID());
    }

    @Test
    void createLobbyChat_CreatesWithCorrectTypeAndParticipants() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1, player2));

        assertNotNull(chatRoom);
        assertEquals(ChatRoomType.LOBBY, chatRoom.getType());
        assertEquals(lobbyId, chatRoom.getLobbyId());
        assertEquals(2, chatRoom.getParticipants().size());
        assertFalse(chatRoom.isClosed());
    }

    @Test
    void createMatchChat_CreatesWithCorrectTypeAndParticipants() {
        ChatRoom chatRoom = ChatRoom.createMatchChat(lobbyId, List.of(player1, player2));

        assertNotNull(chatRoom);
        assertEquals(ChatRoomType.MATCH, chatRoom.getType());
        assertEquals(lobbyId, chatRoom.getLobbyId());
        assertEquals(2, chatRoom.getParticipants().size());
    }

    @Test
    void createPrivateChat_CreatesWithTwoParticipants() {
        ChatRoom chatRoom = ChatRoom.createPrivateChat(player1, player2);

        assertNotNull(chatRoom);
        assertEquals(ChatRoomType.PRIVATE, chatRoom.getType());
        assertEquals(2, chatRoom.getParticipants().size());
        assertNotNull(chatRoom.getConversationId());
        assertNull(chatRoom.getLobbyId());
    }

    @Test
    void createPrivateChat_ThrowsExceptionWithNullPlayers() {
        assertThrows(IllegalArgumentException.class, () ->
            ChatRoom.createPrivateChat(null, player2)
        );

        assertThrows(IllegalArgumentException.class, () ->
            ChatRoom.createPrivateChat(player1, null)
        );
    }

    @Test
    void addParticipant_AddsNewParticipant() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1));

        chatRoom.addParticipant(player2);

        assertEquals(2, chatRoom.getParticipants().size());
        assertTrue(chatRoom.canUserSendMessage(player2));
    }

    @Test
    void addParticipant_DoesNotDuplicateExistingActiveParticipant() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1, player2));

        chatRoom.addParticipant(player2);

        assertEquals(2, chatRoom.getParticipants().size());
    }

    @Test
    void removeParticipant_MarksParticipantAsLeft() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1, player2));

        chatRoom.removeParticipant(player2);

        assertFalse(chatRoom.canUserSendMessage(player2));
        assertTrue(chatRoom.canUserSendMessage(player1));
    }

    @Test
    void canUserSendMessage_ReturnsTrueForActiveParticipant() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1, player2));

        assertTrue(chatRoom.canUserSendMessage(player1));
        assertTrue(chatRoom.canUserSendMessage(player2));
    }

    @Test
    void canUserSendMessage_ReturnsFalseForNonParticipant() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1, player2));

        assertFalse(chatRoom.canUserSendMessage(player3));
    }

    @Test
    void canUserSendMessage_ReturnsFalseWhenChatRoomIsClosed() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1));

        chatRoom.close();

        assertFalse(chatRoom.canUserSendMessage(player1));
        assertTrue(chatRoom.isClosed());
    }

    @Test
    void close_SetsChatRoomAsClosedWithTimestamp() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1));

        assertFalse(chatRoom.isClosed());

        chatRoom.close();

        assertTrue(chatRoom.isClosed());
        assertNotNull(chatRoom.getClosedAt());
    }

    @Test
    void getParticipantIds_ReturnsOnlyActiveParticipants() {
        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1, player2));

        chatRoom.removeParticipant(player2);

        List<PlayerId> activeIds = chatRoom.getParticipantIds();
        assertEquals(1, activeIds.size());
        assertTrue(activeIds.contains(player1));
        assertFalse(activeIds.contains(player2));
    }
}
