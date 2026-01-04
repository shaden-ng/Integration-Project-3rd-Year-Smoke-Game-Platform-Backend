package be.kdg.gameplatformbackend.achievement.infrastructure.messaging.listener;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.achievement.AchievementAcquiredMessage;
import be.kdg.gameplatformbackend.achievement.application.AchievementService;
import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.achievement.infrastructure.messaging.config.AchievementRabbitMQTopology;
import be.kdg.gameplatformbackend.achievement.AchievementRegistrationEvent;
import be.kdg.gameplatformbackend.games.GameId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AchievementEventListener {
    private static final Logger logger = LoggerFactory.getLogger(AchievementEventListener.class);

    private final AchievementService achievementService;

    public AchievementEventListener(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @RabbitListener(queues = AchievementRabbitMQTopology.ACHIEVEMENT_ACQUIRED_QUEUE)
    public void handleAchievementAcquired(AchievementAcquiredMessage acquiredAchievement) {
        logger.info("Received acquired achievement for player {}", acquiredAchievement.playerId());

        PlayerId playerId = new PlayerId(acquiredAchievement.playerId());
        Achievement achievement = achievementService.getAchievementFromGameByDescription(new GameId(acquiredAchievement.gameId()), acquiredAchievement.achievementDescription());
        achievementService.unlockAchievement(playerId, achievement.getId(), acquiredAchievement.unlockedAt());
    }

    @RabbitListener(queues = AchievementRabbitMQTopology.ACHIEVEMENT_REGISTRATION_QUEUE)
    public void handleAchievementRegistration(AchievementRegistrationEvent event) {
        logger.info("Received AchievementRegistrationEvent for game: {} with {} achievements",
                event.gameName(), event.achievements().size());

        try {
            GameId gameId = new GameId(event.gameId());

            event.achievements().forEach(achievementData -> {
                try {
                    achievementService.createAchievement(
                            achievementData.name(),
                            gameId,
                            achievementData.description(),
                            achievementData.iconUrl(),
                            achievementData.pointsReward()
                    );
                    logger.info("Successfully registered achievement '{}' for game: {}",
                            achievementData.name(), event.gameName());
                } catch (Exception e) {
                    logger.error("Failed to register achievement '{}' for game {}: {}",
                            achievementData.name(), event.gameName(), e.getMessage(), e);
                }
            });

            logger.info("Successfully processed {} achievements for game: {}",
                    event.achievements().size(), event.gameName());

        } catch (Exception e) {
            logger.error("Failed to process achievements for game {}: {}",
                    event.gameName(), e.getMessage(), e);
        }
    }
}
