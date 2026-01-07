package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.NoSecurityConfig;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.chat.api.dtos.SendMessageRequest;
import be.kdg.gameplatformbackend.chat.domain.*;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@Import(NoSecurityConfig.class)
class ChatControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private MessageRepository messageRepository;

    @MockitoBean
    private PlayerApi playerApi;

    @Autowired
    private ObjectMapper objectMapper;

    private PlayerId player1Id;
    private PlayerId player2Id;
    private LobbyId lobbyId;

    @BeforeEach
    void setUp() {
        player1Id = new PlayerId(UUID.randomUUID());
        player2Id = new PlayerId(UUID.randomUUID());
        lobbyId = new LobbyId(UUID.randomUUID());

        when(playerApi.getPlayerInfo(player1Id))
                .thenReturn(new PlayerInfo(player1Id.id(), "Player1", "player1.jpg", 10));
        when(playerApi.getPlayerInfo(player2Id))
                .thenReturn(new PlayerInfo(player1Id.id(),"Player2", "player2.jpg", 20));
    }

    @Test
    void createPrivateChatRoom_CreatesNewChatRoom() throws Exception {
        mockMvc.perform(post("/api/chat/rooms/private")
                        .header("X-Player-Id", player1Id.id())
                        .param("otherPlayerId", player2Id.id().toString())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("PRIVATE"))
                .andExpect(jsonPath("$.participantIds", hasSize(2)))
                .andExpect(jsonPath("$.participantIds", containsInAnyOrder(
                        player1Id.id().toString(),
                        player2Id.id().toString()
                )));
    }

    @Test
    void createPrivateChatRoom_ReturnsExistingIfAlreadyExists() throws Exception {
        // Create first chat
        ChatRoom chatRoom = ChatRoom.createPrivateChat(player1Id, player2Id);
        chatRoomRepository.save(chatRoom);

        // Try to create again
        mockMvc.perform(post("/api/chat/rooms/private")
                        .header("X-Player-Id", player1Id.id())
                        .param("otherPlayerId", player2Id.id().toString())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(chatRoom.getId().id().toString()));
    }

    @Test
    void sendMessage_SendsMessageToActiveChatRoom() throws Exception {
        ChatRoom chatRoom = ChatRoom.createPrivateChat(player1Id, player2Id);
        chatRoom = chatRoomRepository.save(chatRoom);

        SendMessageRequest request = new SendMessageRequest("Hello, Player2!");

        mockMvc.perform(post("/api/chat/rooms/{chatRoomId}/messages", chatRoom.getId().id())
                        .header("X-Player-Id", player1Id.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Hello, Player2!"))
                .andExpect(jsonPath("$.senderUsername").value("Player1"))
                .andExpect(jsonPath("$.senderId").value(player1Id.id().toString()));
    }

    @Test
    void getAllMessages_ReturnsAllMessagesInChatRoom() throws Exception {
        ChatRoom chatRoom = ChatRoom.createPrivateChat(player1Id, player2Id);
        chatRoom = chatRoomRepository.save(chatRoom);

        Message msg1 = new Message(new MessageId(UUID.randomUUID()), chatRoom.getId(), player1Id, "Player1", "Message 1");
        Message msg2 = new Message(new MessageId(UUID.randomUUID()), chatRoom.getId(), player2Id, "Player2", "Message 2");
        messageRepository.save(msg1);
        messageRepository.save(msg2);

        mockMvc.perform(get("/api/chat/rooms/{chatRoomId}/messages/all", chatRoom.getId().id())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content", is("Message 1")))
                .andExpect(jsonPath("$[1].content", is("Message 2")));
    }

    @Test
    void getMyPrivateChats_ReturnsAllPrivateChatsForPlayer() throws Exception {
        ChatRoom chat1 = ChatRoom.createPrivateChat(player1Id, player2Id);
        PlayerId player3Id = new PlayerId(UUID.randomUUID());
        ChatRoom chat2 = ChatRoom.createPrivateChat(player1Id, player3Id);

        chatRoomRepository.save(chat1);
        chatRoomRepository.save(chat2);

        mockMvc.perform(get("/api/chat/rooms/private")
                        .header("X-Player-Id", player1Id.id())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].type", everyItem(is("PRIVATE"))));
    }

    @Test
    void closeChatRoom_ClosesTheChatRoom() throws Exception {
        ChatRoom chatRoom = ChatRoom.createPrivateChat(player1Id, player2Id);
        chatRoom = chatRoomRepository.save(chatRoom);

        mockMvc.perform(post("/api/chat/rooms/{chatRoomId}/close", chatRoom.getId().id())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        ChatRoom closedChat = chatRoomRepository.findById(chatRoom.getId()).orElseThrow();
        assert closedChat.isClosed();
    }

    @Test
    void getLobbyChatRoom_ReturnsLobbyChatRoom() throws Exception {
        ChatRoom lobbyChatRoom = ChatRoom.createLobbyChat(lobbyId, List.of(player1Id, player2Id));
        chatRoomRepository.save(lobbyChatRoom);

        mockMvc.perform(get("/api/chat/rooms/lobby/{lobbyId}", lobbyId.id())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("LOBBY"))
                .andExpect(jsonPath("$.lobbyId").value(lobbyId.id().toString()));
    }

    @Test
    void getMatchChatRoom_ReturnsMatchChatRoom() throws Exception {
        ChatRoom matchChatRoom = ChatRoom.createMatchChat(lobbyId, List.of(player1Id, player2Id));
        chatRoomRepository.save(matchChatRoom);

        mockMvc.perform(get("/api/chat/rooms/match/{lobbyId}", lobbyId.id())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("MATCH"))
                .andExpect(jsonPath("$.lobbyId").value(lobbyId.id().toString()));
    }
}
