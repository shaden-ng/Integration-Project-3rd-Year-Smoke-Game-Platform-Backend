package be.kdg.gameplatformbackend.shared.infrastructure.messaging;

import be.kdg.gameplatformbackend.games.api.dto.GameResponse;
import be.kdg.gameplatformbackend.games.application.GameService;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.application.LobbyService;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import be.kdg.gameplatformbackend.shared.infrastructure.messaging.config.RabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.messaging.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Component
public class GameEventListener {

    private static final Logger logger = LoggerFactory.getLogger(GameEventListener.class);

    private final GameService gameService;
    private final LobbyService lobbyService;

    public GameEventListener(GameService gameService, LobbyService lobbyService) {
        this.gameService = gameService;
        this.lobbyService = lobbyService;
    }

    @RabbitListener(queues = "platform.game.registration")
    public void handleGameRegistered(GameRegisteredEvent event) {
        logger.info("Received GameRegisteredEvent for: {}", event.gameName());
        
        try {
            gameService.registerGame(
                new GameId(event.gameId()),
                event.gameName(),
                event.gameDescription(),
                event.price(),
                event.gameServiceUrl(),
                event.minPlayers(),
                event.maxPlayers()
            );
            logger.info("Successfully registered game: {}", event.gameName());
        } catch (Exception e) {
            logger.error("Failed to register game: {}", e.getMessage(), e);
        }
    }

    @GetMapping
    public ResponseEntity<List<GameResponse>> getAllGames() {

        List<GameResponse> responses = gameService.getAllGames().stream()
                .map(GameResponse::from)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @RabbitListener(queues = RabbitMQTopology.GAME_STATUS_QUEUE)
    public void handleGameStarted(GameStartedEvent event) {
        logger.info("Received a GameStarted event for a game instance of: {}", event.gameInstanceId());
    }

    @RabbitListener(queues = RabbitMQTopology.GAME_STATUS_QUEUE)
    public void handleGameFinished(GameFinishedEvent event) {

        logger.info("Received a GameFinished event for a game instance of: {}; Result of game: {}",
                event.gameInstanceId(), event.gameEndResult());


        try {
            lobbyService.closeLobbyAfterGame(new LobbyId(event.lobbyId()));
            logger.info("Successfully closed lobby {} after game finished!", event.lobbyId());
        } catch (Exception e) {
            logger.error("Failed to close lobby with ID {{}}: {}", event.lobbyId(), e.getMessage(), e);
        }
    }
}