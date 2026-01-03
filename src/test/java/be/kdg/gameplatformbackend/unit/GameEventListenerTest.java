package be.kdg.gameplatformbackend.unit;

import be.kdg.gameplatformbackend.achievement.AchievementRegistrationDto;
import be.kdg.gameplatformbackend.games.application.GameService;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.listeners.GameRegistrationListener;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameRegisteredEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.publisher.GameEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameEventListenerTest {

    @Mock
    private GameService gameService;

    @Mock
    private GameEventPublisher gameEventPublisherr;

    private GameRegistrationListener gameRegistrationListener;

    @BeforeEach
    void setUp() {
        gameRegistrationListener = new GameRegistrationListener(gameService, gameEventPublisherr);
    }

    @Test
    void whenGameRegisteredEventReceived_thenGameServiceRegisterGameIsCalled() {
        // Given
        UUID gameId = UUID.randomUUID();
        GameRegisteredEvent event = new GameRegisteredEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                gameId,
                "Tic-Tac-Toe",
                "Classic Tic-Tac-Toe game",
                BigDecimal.ZERO,
                "http://localhost:8080",
                2,
                2,
                "tic-tac-toe-banner-image-random",
                "tic-tac-toe-display-image-random",
                new String[]{"screenshotOfGame1", "ssOfTTT2", "ssOfWin"},
                new String[]{"req1", "req2", "req3"},
                new String[]{"x", "x", "x"},
                "TestTeam",
                LocalDateTime.now(),
                List.of(
                        new AchievementRegistrationDto(
                                "First Victory",
                                "Win your first Tic-Tac-Toe game",
                                "https://example.com/icons/first-win.png",
                                100
                        )
                        , new AchievementRegistrationDto(
                                "Perfect Game",
                                "Win without your opponent scoring",
                                "https://example.com/icons/perfect.png",
                                250
                        ))
        );

        // When
        gameRegistrationListener.handleGameRegistered(event);

        // Then
        verify(gameService).registerGame(
                eq(new GameId(gameId)),
                eq("Tic-Tac-Toe"),
                eq("Classic Tic-Tac-Toe game"),
                eq(BigDecimal.ZERO),
                eq("http://localhost:8080"),
                eq(2),
                eq(2),
                eq("tic-tac-toe-banner-image-random"),
                eq("tic-tac-toe-display-image-random"),
                eq(new String[]{"screenshotOfGame1", "ssOfTTT2", "ssOfWin"}),
                eq(new String[]{"req1", "req2", "req3"}),
                eq(new String[]{"x", "x", "x"}),
                eq("TestTeam"),
                any(LocalDateTime.class)
        );
    }

    @Test
    void whenGameRegisteredEventFails_thenExceptionIsLogged() {
        // Given
        GameRegisteredEvent event = new GameRegisteredEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                UUID.randomUUID(),
                "Tic-Tac-Toe",
                "Classic Tic-Tac-Toe game",
                BigDecimal.ZERO,
                "http://localhost:8080",
                2,
                2,
                "tic-tac-toe-banner-image-random",
                "tic-tac-toe-display-image-random",
                new String[]{"screenshotOfGame1", "ssOfTTT2", "ssOfWin"},
                new String[]{"req1", "req2", "req3"},
                new String[]{"x", "x", "x"},
                "TestTeam",
                LocalDateTime.now(),
                List.of(
                        new AchievementRegistrationDto(
                                "First Victory",
                                "Win your first Tic-Tac-Toe game",
                                "https://example.com/icons/first-win.png",
                                100
                        )
                        , new AchievementRegistrationDto(
                                "Perfect Game",
                                "Win without your opponent scoring",
                                "https://example.com/icons/perfect.png",
                                250
                        ))
        );

        doThrow(new RuntimeException("Database error"))
                .when(gameService).registerGame(any(), any(), any(), any(), any(), anyInt(), anyInt(), any(), any(), any(), any(), any(), any(), any());

        // Then
        gameRegistrationListener.handleGameRegistered(event);

        // And
        verify(gameService).registerGame(any(), any(), any(), any(), any(), anyInt(), anyInt(), any(), any(), any(), any(), any(), any(), any());
    }
}