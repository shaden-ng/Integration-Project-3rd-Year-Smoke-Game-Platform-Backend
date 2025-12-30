package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.NoSecurityConfig;
import be.kdg.gameplatformbackend.account.domain.LibraryItemRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.domain.GameRepository;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.api.dto.*;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.chat.ChatApi;
import be.kdg.gameplatformbackend.chat.ChatInfo;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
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
import java.math.*;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@Import(NoSecurityConfig.class)
class LobbyControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LobbyRepository lobbyRepository;

    @MockitoBean
    private PlayerApi playerApi;

    @MockitoBean
    private GameApi gameApi;

    @MockitoBean
    private ChatApi chatApi;

    @MockitoBean
    private GameRepository gameRepository;

    @MockitoBean
    private LibraryItemRepository libraryItemRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private PlayerId player1Id;
    private PlayerId player2Id;
    private GameId gameId;

    @BeforeEach
    void setUp() {
        player1Id = new PlayerId(UUID.randomUUID());
        player2Id = new PlayerId(UUID.randomUUID());
        gameId = new GameId(UUID.randomUUID());

        Game game = createMockGame(gameId);

        when(playerApi.getPlayerInfo(player1Id))
                .thenReturn(new PlayerInfo("Player1", "player1.png"));

        when(playerApi.getPlayerInfo(player2Id))
                .thenReturn(new PlayerInfo("Player2", "player2.png"));

        when(playerApi.playerOwnsGame(any(PlayerId.class), any(GameId.class)))
                .thenReturn(true);

        when(gameRepository.getGameById(gameId)).thenReturn(Optional.of(game));
        when(libraryItemRepository.existsByPlayerIdAndGameId(any(), any())).thenReturn(true);

        when(chatApi.getChatRoomByLobbyId(any(LobbyId.class)))
                .thenReturn(new ChatInfo(UUID.randomUUID(), List.of(), LocalDateTime.now(), false));
        doNothing().when(chatApi).addParticipant(any(ChatRoomId.class), any(PlayerId.class));
        doNothing().when(chatApi).sendSystemMessage(any(LobbyId.class), anyString());
    }

    private Player createMockPlayer(PlayerId id, String userName, String profilePicture) {
        return new Player(
                id,
                userName,
                "email@test.com",
                "password123",
                profilePicture,
                null,
                0
        );
    }


    private Game createMockGame(GameId id) {
        return new Game(
                id,
                "Test Game",
                "Description",
                BigDecimal.valueOf(9.99),
                "image.png",
                1,
                4,
                "https://example.com/tictactoe.jpg",
                "https://example.com/tttdiplay.jpg",
                new String[]{"https://example.com/tictactoe-screen1.jpg"},
                new String[]{"Requirement1"},
                new String[]{"Feature1"},
                "",
                LocalDateTime.now()
        );
    }


    @Test
    void createLobby_ShouldReturnCreatedLobby_WhenValidRequest() throws Exception {
        CreateLobbyRequest request = new CreateLobbyRequest(gameId.id());

        mockMvc.perform(post("/api/lobbies")
                        .header("X-Player-Id", player1Id.id().toString())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.gameId").value(gameId.id().toString()))
                .andExpect(jsonPath("$.state").value("WAITING"))
                .andExpect(jsonPath("$.host").value(player1Id.id().toString()))
                .andExpect(jsonPath("$.players").isArray())
                .andExpect(jsonPath("$.players", hasSize(1)))
                .andExpect(jsonPath("$.players[0].playerId").value(player1Id.id().toString()))
                .andExpect(jsonPath("$.players[0].userName").value("Player1"));

        doNothing().when(gameApi).validateGameExists(any(GameId.class));

    }


    @Test
    void joinLobby_ShouldAddPlayerToLobby_WhenValidRequest() throws Exception {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                player1Id,
                "Player1",
                "player1.png"
        );
        Lobby savedLobby = lobbyRepository.createLobby(lobby);

        mockMvc.perform(post("/api/lobbies/{lobbyId}/join", savedLobby.getId().id())
                        .header("X-Player-Id", player2Id.id().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.players", hasSize(2)))
                .andExpect(jsonPath("$.players[0].playerId").value(player1Id.id().toString()))
                .andExpect(jsonPath("$.players[1].playerId").value(player2Id.id().toString()))
                .andExpect(jsonPath("$.players[1].userName").value("Player2"));

        verify(playerApi).getPlayerInfo(player2Id);
    }

    @Test
    void leaveLobby_ShouldRemovePlayer_WhenPlayerInLobby() throws Exception {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                player1Id,
                "Player1",
                "player1.png"
        );
        lobby.addPlayer(player2Id, "Player2", "player2.png");
        Lobby savedLobby = lobbyRepository.saveLobby(lobby);

        mockMvc.perform(post("/api/lobbies/{lobbyId}/leave", savedLobby.getId().id())
                        .header("X-Player-Id", player2Id.id().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/lobbies/{lobbyId}", savedLobby.getId().id())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.players", hasSize(1)))
                .andExpect(jsonPath("$.players[0].playerId").value(player1Id.id().toString()));
    }

    @Test
    void setPlayerReady_ShouldUpdateReadyStatus_WhenPlayerInLobby() throws Exception {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                player1Id,
                "Player1",
                "player1.png"
        );
        Lobby savedLobby = lobbyRepository.createLobby(lobby);

        SetReadyRequest request = new SetReadyRequest(true);

        mockMvc.perform(put("/api/lobbies/{lobbyId}/ready", savedLobby.getId().id())
                        .header("X-Player-Id", player1Id.id().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void startGame_ShouldChangeLobbyState_WhenAllPlayersReady() throws Exception {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                player1Id,
                "Player1",
                "player1.png"
        );
        lobby.setPlayerReady(player1Id, true);
        Lobby savedLobby = lobbyRepository.saveLobby(lobby);

        mockMvc.perform(post("/api/lobbies/{lobbyId}/start", savedLobby.getId().id())
                        .header("X-Player-Id", player1Id.id().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("IN_PROGRESS"));
    }


    @Test
    void getAvailableLobbies_ShouldReturnOnlyWaitingLobbies() throws Exception {
        Lobby waitingLobby1 = new Lobby(new LobbyId(UUID.randomUUID()), gameId, player1Id, "Player1", "player1.png");
        lobbyRepository.createLobby(waitingLobby1);

        Lobby waitingLobby2 = new Lobby(new LobbyId(UUID.randomUUID()), gameId, player2Id, "Player2", "player2.png");
        lobbyRepository.createLobby(waitingLobby2);

        Lobby inProgressLobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                LobbyState.IN_PROGRESS,
                player1Id,
                java.util.List.of(new LobbyPlayer(player1Id, "Player1", "player1.png", true)),
                java.time.LocalDateTime.now()
        );
        lobbyRepository.createLobby(inProgressLobby);

        mockMvc.perform(get("/api/lobbies/available")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].state", everyItem(is("WAITING"))));
    }

    @Test
    void getPlayerLobbies_ShouldReturnOnlyLobbiesWithPlayer() throws Exception {
        Lobby lobbyWithPlayer = new Lobby(new LobbyId(UUID.randomUUID()), gameId, player1Id, "Player1", "player1.png");
        lobbyRepository.createLobby(lobbyWithPlayer);

        Lobby lobbyWithoutPlayer = new Lobby(new LobbyId(UUID.randomUUID()), gameId, player2Id, "Player2", "player2.png");
        lobbyRepository.createLobby(lobbyWithoutPlayer);

        mockMvc.perform(get("/api/lobbies/player")
                        .header("X-Player-Id", player1Id.id().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].host").value(player1Id.id().toString()));
    }

    @Test
    void finishGame_ShouldChangeLobbyStateToFinished() throws Exception {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                LobbyState.IN_PROGRESS,
                player1Id,
                java.util.List.of(new LobbyPlayer(player1Id, "Player1", "player1.png", true)),
                java.time.LocalDateTime.now()
        );
        Lobby savedLobby = lobbyRepository.createLobby(lobby);

        mockMvc.perform(post("/api/lobbies/{lobbyId}/finish", savedLobby.getId().id())
                        .header("X-Player-Id", player1Id.id().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("FINISHED"));
    }

    @Test
    void cancelGame_ShouldChangeLobbyStateToCancelled() throws Exception {
        Lobby lobby = new Lobby(new LobbyId(UUID.randomUUID()), gameId, player1Id, "Player1", "player1.png");
        Lobby savedLobby = lobbyRepository.createLobby(lobby);

        mockMvc.perform(post("/api/lobbies/{lobbyId}/cancel", savedLobby.getId().id())
                        .header("X-Player-Id", player1Id.id().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("CANCELLED"));
    }

}
