package be.kdg.gameplatformbackend.games.infrastructure.messaging.listeners;

import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.application.GameService;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.config.GameRabbitMQTopology;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameRegisteredEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.publisher.GameEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameRegistrationListener {
    private static final Logger logger = LoggerFactory.getLogger(GameRegistrationListener.class);

    private final GameService gameService;
    private final GameEventPublisher gameEventPublisher;

    public GameRegistrationListener(GameService gameService, GameEventPublisher gameEventPublisher) {
        this.gameService = gameService;
        this.gameEventPublisher = gameEventPublisher;
    }

    @RabbitListener(queues = GameRabbitMQTopology.GAME_REGISTRATION_QUEUE)
    public void handleGameRegistered(GameRegisteredEvent event) {
        logger.info("Received GameRegisteredEvent for: {}", event.gameName());

        try {
            if (event.catalogGameId() == null) {
                logger.error("Received GameRegisteredEvent with null catalogGameId for game: {}", event.gameName());
                return;
            }

            gameService.registerGame(
                new GameId(event.catalogGameId()),
                    event.gameName(),
                    event.gameDescription(),
                    event.price(),
                    event.gameServiceUrl(),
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
            logger.info("Successfully registered game: {}", event.gameName());

            if (event.achievements() != null && !event.achievements().isEmpty() ) {
                gameEventPublisher.publishAchievementRegistration(event);
            }

        } catch (Exception e) {
            logger.error("Failed to register game: {}", e.getMessage(), e);
        }
    }

}
