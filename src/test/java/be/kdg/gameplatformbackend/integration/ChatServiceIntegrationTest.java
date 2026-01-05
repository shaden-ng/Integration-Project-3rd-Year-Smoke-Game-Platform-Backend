package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.chat.application.ChatService;
import be.kdg.gameplatformbackend.chat.domain.*;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ChatServiceIntegrationTest {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private MessageRepository messageRepository;

    @MockitoBean
    private PlayerApi playerApi;

    private PlayerId player1Id;
    private PlayerId player2Id;
    private PlayerId player3Id;
    private LobbyId lobbyId;

    @BeforeEach
    void setUp() {
        player1Id = new PlayerId(UUID.randomUUID());
        player2Id = new PlayerId(UUID.randomUUID());
        player3Id = new PlayerId(UUID.randomUUID());
        lobbyId = new LobbyId(UUID.randomUUID());

        when(playerApi.getPlayerInfo(player1Id))
                .thenReturn(new PlayerInfo(player1Id.id(),"Player1", "player1.jpg", 10));
        when(playerApi.getPlayerInfo(player2Id))
                .thenReturn(new PlayerInfo(player2Id.id(), "Player2", "player2.jpg", 20));
        when(playerApi.getPlayerInfo(player3Id))
                .thenReturn(new PlayerInfo(player3Id.id(), "Player3", "player3.jpg", 30));
    }

    @Test
    void createLobbyChatRoom_CreatesNewChatRoom() {
        ChatRoom chatRoom = chatService.createLobbyChatRoom(lobbyId, List.of(player1Id, player2Id));

        assertNotNull(chatRoom);
        assertNotNull(chatRoom.getId());
        assertEquals(ChatRoomType.LOBBY, chatRoom.getType());
        assertEquals(2, chatRoom.getParticipantIds().size());
        assertTrue(chatRoom.getParticipantIds().contains(player1Id));
        assertTrue(chatRoom.getParticipantIds().contains(player2Id));
    }

    @Test
    void createLobbyChatRoom_ReturnsExistingIfAlreadyExists() {
        ChatRoom first = chatService.createLobbyChatRoom(lobbyId, List.of(player1Id));
        ChatRoom second = chatService.createLobbyChatRoom(lobbyId, List.of(player1Id, player2Id));

        assertEquals(first.getId(), second.getId());
    }

    @Test
    void createMatchChatRoom_CreatesNewChatRoom() {
        ChatRoom chatRoom = chatService.createMatchChatRoom(lobbyId, List.of(player1Id, player2Id));

        assertNotNull(chatRoom);
        assertEquals(ChatRoomType.MATCH, chatRoom.getType());
        assertEquals(lobbyId, chatRoom.getLobbyId());
    }

    @Test
    void createPrivateChatRoom_CreatesNewPrivateChat() {
        ChatRoom chatRoom = chatService.createPrivateChatRoom(player1Id, player2Id);

        assertNotNull(chatRoom);
        assertEquals(ChatRoomType.PRIVATE, chatRoom.getType());
        assertEquals(2, chatRoom.getParticipantIds().size());
        assertNotNull(chatRoom.getConversationId());
    }

    @Test
    void createPrivateChatRoom_ReturnsExistingIfAlreadyExists() {
        ChatRoom first = chatService.createPrivateChatRoom(player1Id, player2Id);
        ChatRoom second = chatService.createPrivateChatRoom(player2Id, player1Id);

        assertEquals(first.getId(), second.getId());
    }

    @Test
    void sendMessage_SendsMessageToActiveChatRoom() {
        ChatRoom chatRoom = chatService.createPrivateChatRoom(player1Id, player2Id);

        Message message = chatService.sendMessage(chatRoom.getId(), player1Id, "Hello!");

        assertNotNull(message);
        assertEquals("Hello!", message.getContent());
        assertEquals(player1Id, message.getSenderId());
        assertEquals("Player1", message.getSenderUsername());
    }

    @Test
    void sendMessage_ThrowsExceptionWhenSenderNotParticipant() {
        ChatRoom chatRoom = chatService.createPrivateChatRoom(player1Id, player2Id);

        assertThrows(IllegalStateException.class, () ->
            chatService.sendMessage(chatRoom.getId(), player3Id, "I'm not in this chat")
        );
    }

    @Test
    void sendSystemMessage_SendsSystemMessageToChatRoom() {
        ChatRoom chatRoom = chatService.createLobbyChatRoom(lobbyId, List.of(player1Id));

        Message systemMessage = chatService.sendSystemMessage(chatRoom.getId(), "Player joined");

        assertNotNull(systemMessage);
        assertTrue(systemMessage.isSystemMessage());
        assertEquals("Player joined", systemMessage.getContent());
    }

    @Test
    void getMessages_ReturnsPagedMessages() {
        ChatRoom chatRoom = chatService.createPrivateChatRoom(player1Id, player2Id);

        chatService.sendMessage(chatRoom.getId(), player1Id, "Message 1");
        chatService.sendMessage(chatRoom.getId(), player2Id, "Message 2");
        chatService.sendMessage(chatRoom.getId(), player1Id, "Message 3");

        Page<Message> messages = chatService.getMessages(chatRoom.getId(), 0, 10);

        assertEquals(3, messages.getTotalElements());
    }

    @Test
    void getAllMessages_ReturnsAllMessages() {
        ChatRoom chatRoom = chatService.createPrivateChatRoom(player1Id, player2Id);

        chatService.sendMessage(chatRoom.getId(), player1Id, "Message 1");
        chatService.sendMessage(chatRoom.getId(), player2Id, "Message 2");

        List<Message> messages = chatService.getAllMessages(chatRoom.getId());

        assertEquals(2, messages.size());
        assertEquals("Message 1", messages.get(0).getContent());
        assertEquals("Message 2", messages.get(1).getContent());
    }

    @Test
    void addParticipant_AddsParticipantToChatRoom() {
        ChatRoom chatRoom = chatService.createLobbyChatRoom(lobbyId, List.of(player1Id));

        chatService.addParticipant(chatRoom.getId(), player2Id);

        ChatRoom updated = chatService.getChatRoom(chatRoom.getId());
        assertEquals(2, updated.getParticipantIds().size());
        assertTrue(updated.canUserSendMessage(player2Id));
    }

    @Test
    void closeChatRoom_ClosesTheChatRoom() {
        ChatRoom chatRoom = chatService.createPrivateChatRoom(player1Id, player2Id);

        chatService.closeChatRoom(chatRoom.getId());

        ChatRoom closed = chatService.getChatRoom(chatRoom.getId());
        assertTrue(closed.isClosed());
        assertFalse(closed.canUserSendMessage(player1Id));
    }

    @Test
    void deleteChatRoom_DeletesChatRoomAndMessages() {
        ChatRoom chatRoom = chatService.createPrivateChatRoom(player1Id, player2Id);
        chatService.sendMessage(chatRoom.getId(), player1Id, "Test message");

        chatService.deleteChatRoom(chatRoom.getId());

        assertThrows(NotFoundException.class, () ->
            chatService.getChatRoom(chatRoom.getId())
        );
    }

    @Test
    void getPrivateChatsForPlayer_ReturnsAllPrivateChatsForPlayer() {
        chatService.createPrivateChatRoom(player1Id, player2Id);
        chatService.createPrivateChatRoom(player1Id, player3Id);

        List<ChatRoom> chats = chatService.getPrivateChatsForPlayer(player1Id);

        assertEquals(2, chats.size());
        assertTrue(chats.stream().allMatch(c -> c.getType() == ChatRoomType.PRIVATE));
    }

    @Test
    void getPrivateChatBetweenPlayers_ReturnsExistingChat() {
        ChatRoom created = chatService.createPrivateChatRoom(player1Id, player2Id);

        ChatRoom found = chatService.getPrivateChatBetweenPlayers(player1Id, player2Id);

        assertEquals(created.getId(), found.getId());
    }

    @Test
    void getPrivateChatBetweenPlayers_ThrowsNotFoundIfDoesNotExist() {
        assertThrows(NotFoundException.class, () ->
            chatService.getPrivateChatBetweenPlayers(player1Id, player2Id)
        );
    }
}
