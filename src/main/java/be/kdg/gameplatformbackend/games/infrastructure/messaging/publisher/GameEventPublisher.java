package be.kdg.gameplatformbackend.games.infrastructure.messaging.publisher;

import be.kdg.gameplatformbackend.achievement.AchievementRegistrationEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameRegisteredEvent;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class GameEventPublisher {
    private static final Logger logger = LoggerFactory.getLogger(GameEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public GameEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishAchievementRegistration(GameRegisteredEvent event) {
        try {

            AchievementRegistrationEvent achievementEvent = new AchievementRegistrationEvent(
                    UUID.randomUUID(),
                    LocalDateTime.now(),
                    event.catalogGameId(),
                    event.gameName(),
                    event.achievements()
            );

            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    RabbitMQTopology.ACHIEVEMENT_REGISTRATION_ROUTING_KEY,
                    achievementEvent
            );

            logger.info("Published AchievementRegistrationEvent for game: {} with {} achievements",
                    event.gameName(),  event.achievements().size());

        } catch (Exception e) {
            logger.error("Failed to publish achievement registration for game {}: {}",
                    event.gameName(), e.getMessage(), e);
        }
    }
}