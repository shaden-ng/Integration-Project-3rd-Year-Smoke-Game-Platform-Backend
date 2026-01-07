package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.NoSecurityConfig;
import be.kdg.gameplatformbackend.achievement.AchievementRegistrationDto;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameRegisteredEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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
    private GameApi gameApi;

    @MockitoBean
    private PlayerApi playerApi;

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
                "https://example.com/tictactoe-display.jpg",
                new String[]{"https://example.com/tictactoe-screen1.jpg"},
                new String[]{"Requirement1"},
                new String[]{"Feature1"},
                "Developer Team",
                LocalDateTime.now(),
                false,
                List.of(
                        new AchievementRegistrationDto(
                                "Three of a kind!",
                                "Win three consecutively Tic-Tac-Toe games",
                                "https://png.pngtree.com/thumb_back/fh260/background/20240810/pngtree-three-of-kind-with-three-of-aces-king-and-queen-in-image_16127527.jpg",
                                100,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 3}",
                                true
                        ),
                        new AchievementRegistrationDto(
                                "First Victory",
                                "Win your first Tic-Tac-Toe game",
                                "https://example.com/icons/first-win.png",
                                100,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 1}",
                                true
                        ),
                        new AchievementRegistrationDto(
                                "Tic-Tac-Toe Master",
                                "Win 10 Tic-Tac-Toe games",
                                "https://example.com/icons/master.png",
                                500,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 10}",
                                true
                        ),
                        new AchievementRegistrationDto(
                                "Perfect Game",
                                "Win without your opponent scoring",
                                "https://example.com/icons/perfect.png",
                                250,
                                "CUSTOM_PATTERN",
                                "{\"pattern\": \"perfect_game\"}",
                                false
                        )
                )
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
                "https://example.com/tictactoe-display.jpg",
                new String[]{"https://example.com/tictactoe-screen1.jpg"},
                new String[]{"Requirement1"},
                new String[]{"Feature1"},
                "Developer Team",
                LocalDateTime.now(),
                false,
                List.of(
                        new AchievementRegistrationDto(
                                "Three of a kind!",
                                "Win three consecutively Tic-Tac-Toe games",
                                "https://png.pngtree.com/thumb_back/fh260/background/20240810/pngtree-three-of-kind-with-three-of-aces-king-and-queen-in-image_16127527.jpg",
                                100,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 3}",
                                true
                        ),
                        new AchievementRegistrationDto(
                                "First Victory",
                                "Win your first Tic-Tac-Toe game",
                                "https://example.com/icons/first-win.png",
                                100,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 1}",
                                true
                        ),
                        new AchievementRegistrationDto(
                                "Tic-Tac-Toe Master",
                                "Win 10 Tic-Tac-Toe games",
                                "https://example.com/icons/master.png",
                                500,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 10}",
                                true
                        ),
                        new AchievementRegistrationDto(
                                "Perfect Game",
                                "Win without your opponent scoring",
                                "https://example.com/icons/perfect.png",
                                250,
                                "CUSTOM_PATTERN",
                                "{\"pattern\": \"perfect_game\"}",
                                false
                        )
                )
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

        GameDto mockGameInfo = new GameDto(
                gameId,
                event.gameName(),
                event.gameDescription(),
                event.gameServiceUrl(),
                event.price(),
                event.minPlayers(),
                event.maxPlayers(),
                event.bannerImage(),
                event.displayImage(),
                event.screenshots(),
                event.requirements(),
                event.features(),
                event.developer(),
                event.releaseDate(),
                event.isDirectUrl()
        );

        when(gameApi.getGameInfo(new GameId(gameId)))
                .thenReturn(mockGameInfo);

        PlayerInfo mockPlayerInfo = new PlayerInfo(
                UUID.randomUUID(),
                "TestPlayer",
                "TestPlayer",
                10
        );

        when(playerApi.getPlayerInfo(any()))
                .thenReturn(mockPlayerInfo);

        // add game to player's library
        webTestClient.post()
                .uri("/api/players/{playerId}/library/games/{gameId}", playerId, gameId)
                .exchange()
                .expectStatus().isCreated();
    }


}


