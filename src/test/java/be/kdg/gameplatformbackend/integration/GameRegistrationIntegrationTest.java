package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.NoSecurityConfig;
import be.kdg.gameplatformbackend.account.domain.GameInfo;
import be.kdg.gameplatformbackend.account.infrastructure.game.GameServiceClient;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.domain.GameClient;
import be.kdg.gameplatformbackend.lobby.domain.PlayerInfo;
import be.kdg.gameplatformbackend.lobby.infrastructure.player.PlayerServiceClient;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.events.GameRegisteredEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Import(NoSecurityConfig.class)
@ActiveProfiles("test")
class GameRegistrationIntegrationTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private WebTestClient webTestClient;

    @MockitoBean
    private GameClient lobbyGameClient;

    @MockitoBean
    private GameServiceClient gameServiceClient;

    @MockitoBean
    private PlayerServiceClient playerServiceClient;

    @Autowired
    public void setupWebClient(@LocalServerPort int port) {
        this.webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void scenario1_whenGameRegistrationEventReceived_thenGameIsSavedInDatabase() {
        // Given
        UUID gameId = UUID.randomUUID();
        GameRegisteredEvent event = new GameRegisteredEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                gameId,
                "Tic-Tac-Toe",
                "Classic Tic-Tac-Toe game for two players",
                BigDecimal.ZERO,
                "http://localhost:8081",
                2,
                2,
                "https://example.com/tictactoe.jpg",
                new String[]{"https://example.com/tictactoe-screen1.jpg"}
        );

        // When
        rabbitTemplate.convertAndSend(
                "game-platform-exchange",
                "game.registered",
                event
        );

        // Then
        await().untilAsserted(() -> webTestClient.get()
                .uri("/api/games")
                .exchange()
                .expectStatus().isOk());
    }

    @Test
    void scenario2_whenGameIsRegistered_thenPlayersCanSeeItInGameList() {
        UUID gameId = UUID.randomUUID();

        GameRegisteredEvent event = new GameRegisteredEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                gameId,
                "Tic-Tac-Toe",
                "Classic Tic-Tac-Toe game for two players",
                BigDecimal.ZERO,
                "http://localhost:8081",
                2,
                2,
                "https://example.com/tictactoe.jpg",
                new String[]{"https://example.com/tictactoe-screen1.jpg"}
        );

        rabbitTemplate.convertAndSend(
                "game-platform-exchange",
                "game.registered",
                event
        );

        await().untilAsserted(() -> webTestClient.get()
                .uri("/api/games")
                .exchange()
                .expectStatus().isOk());

        UUID playerId = UUID.fromString("11111111-1111-1111-1111-111111111112");

        GameInfo mockGameInfo = new GameInfo(
                gameId,
                event.gameName(),
                event.gameDescription(),
                event.price(),
                event.gameServiceUrl(),
                event.minPlayers(),
                event.maxPlayers(),
                event.displayImage(),
                event.screenshots()
        );

        when(gameServiceClient.getGameInfo(new GameId(gameId)))
                .thenReturn(mockGameInfo);

        PlayerInfo mockPlayerInfo = new PlayerInfo(
                playerId.toString(),
                "TestPlayer"
        );

        when(playerServiceClient.getPlayerInfo(any()))
                .thenReturn(mockPlayerInfo);

        // add game to player's library
        webTestClient.post()
                .uri("/api/players/{playerId}/library/games/{gameId}", playerId, gameId)
                .exchange()
                .expectStatus().isCreated();


        webTestClient.post()
                .uri("/api/lobbies")
                .header("X-Player-Id", playerId.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        { "gameId": "%s" }
                        """.formatted(gameId))
                .exchange()
                .expectStatus().isCreated();
    }


}


