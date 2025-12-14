package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.NoSecurityConfig;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.application.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.*;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@WithMockUser(username = "TestHost", roles = {"PLAYER"})
@Import(NoSecurityConfig.class)
class MatchControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private PlayerId hostPlayerId;
    private LobbyId lobbyId;
    private Lobby testLobby;

    @BeforeEach
    void setUp() {
        hostPlayerId = new PlayerId(UUID.randomUUID());
        lobbyId = new LobbyId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        testLobby = new Lobby(
                lobbyId,
                gameId,
                LobbyState.IN_PROGRESS,
                hostPlayerId,
                java.util.List.of(
                        new LobbyPlayer(hostPlayerId, "TestHost", "host.png", true)
                ),
                java.time.LocalDateTime.now()
        );
        lobbyRepository.createLobby(testLobby);
    }

    @Test
    void createMatch_ShouldReturnCreatedMatch_WhenValidRequest() throws Exception {
        UUID gameInstanceId = UUID.randomUUID();

        mockMvc.perform(post("/api/matches")
                        .param("lobbyId", lobbyId.id().toString())
                        .param("gameInstanceId", gameInstanceId.toString())
                        .header("X-Player-Id", hostPlayerId.id().toString())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.lobbyId").value(lobbyId.id().toString()))
                .andExpect(jsonPath("$.gameInstanceId").value(gameInstanceId.toString()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.startTime").exists())
                .andExpect(jsonPath("$.endTime").doesNotExist());
    }

    @Test
    void getMatch_ShouldReturnMatch_WhenMatchExists() throws Exception {
        Match match = new Match(new MatchId(UUID.randomUUID()), lobbyId);
        Match savedMatch = matchRepository.saveMatch(match);

        mockMvc.perform(get("/api/matches/{matchId}", savedMatch.getId().id())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedMatch.getId().id().toString()))
                .andExpect(jsonPath("$.lobbyId").value(lobbyId.id().toString()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }


    @Test
    void cancelMatch_ShouldUpdateMatchStatus_WhenMatchIsInProgress() throws Exception {
        Match match = new Match(new MatchId(UUID.randomUUID()), lobbyId);
        Match savedMatch = matchRepository.saveMatch(match);

        mockMvc.perform(post("/api/matches/{matchId}/cancel", savedMatch.getId().id())
                        .contentType(MediaType.APPLICATION_JSON).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedMatch.getId().id().toString()))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.endTime").exists());
    }


    @Test
    void matchLifecycle_ShouldWorkCorrectly_FromCreationToFinish() throws Exception {
        UUID gameInstanceId = UUID.randomUUID();

        String createResponse = mockMvc.perform(post("/api/matches")
                        .param("lobbyId", lobbyId.id().toString())
                        .param("gameInstanceId", gameInstanceId.toString())
                        .header("X-Player-Id", hostPlayerId.id().toString())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String matchId = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(get("/api/matches/{matchId}", matchId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(post("/api/matches/{matchId}/finish", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"));

        mockMvc.perform(get("/api/matches/{matchId}", matchId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.endTime").exists());
    }
}