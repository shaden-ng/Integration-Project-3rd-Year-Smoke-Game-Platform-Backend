package be.kdg.gameplatformbackend.achievement.infrastructure.messaging.config;

import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AchievementRabbitMQTopology {

    public static final String ACHIEVEMENT_REGISTRATION_QUEUE = "achievement.registration";

    @Bean
    Queue achievementRegistrationQueue() {
        return QueueBuilder.durable(ACHIEVEMENT_REGISTRATION_QUEUE).build();
    }

    @Bean
    Binding bindAchievementRegistration(Queue achievementRegistrationQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(achievementRegistrationQueue)
                .to(gamePlatformExchange)
                .with(RabbitMQTopology.ACHIEVEMENT_REGISTRATION_ROUTING_KEY);
    }
}
