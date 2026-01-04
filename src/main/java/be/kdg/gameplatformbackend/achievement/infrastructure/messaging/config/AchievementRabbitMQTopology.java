package be.kdg.gameplatformbackend.achievement.infrastructure.messaging.config;

import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AchievementRabbitMQTopology {
    public static final String ACHIEVEMENT_REGISTRATION_QUEUE = "achievement.registration";
    public static final String ACHIEVEMENT_ACQUIRED_QUEUE = "achievement.acquired";
    public static final String GAME_MOVE_MADE_QUEUE = "platform.game.move.made";

    @Bean
    Queue achievementRegistrationQueue() {
        return QueueBuilder.durable(ACHIEVEMENT_REGISTRATION_QUEUE).build();
    }
    @Bean
    Queue achievementAcquiredQueue() {
        return QueueBuilder.durable(ACHIEVEMENT_ACQUIRED_QUEUE).build();
    }

    @Bean
    Queue gameMoveQueue() {
        return QueueBuilder.durable(GAME_MOVE_MADE_QUEUE).build();
    }

    @Bean
    Binding bindAchievementRegistration(Queue achievementRegistrationQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(achievementRegistrationQueue)
                .to(gamePlatformExchange)
                .with(RabbitMQTopology.ACHIEVEMENT_REGISTRATION_ROUTING_KEY);
    }
    @Bean
    Binding bindAchievementRecquired(Queue achievementAcquiredQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(achievementAcquiredQueue)
                .to(gamePlatformExchange)
                .with(RabbitMQTopology.ACHIEVEMENT_ACQCUIRED_ROUTING_KEY);
    }

    @Bean
    Binding bindGameMoveToAchievement(Queue gameMoveQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(gameMoveQueue)
                .to(gamePlatformExchange)
                .with(RabbitMQTopology.GAME_MOVE_MADE_ROUTING_KEY);
    }
}
