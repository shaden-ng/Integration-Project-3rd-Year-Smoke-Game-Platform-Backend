package be.kdg.gameplatformbackend.achievement.infrastructure.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AchievementRabbitMQTopology {

    //TODO
    public static final String EXCHANGE = "game-platform-exchange";

    public static final String GAME_REGISTRATION_FOR_ACHIEVEMENTS_QUEUE = "achievement.game.registration";

    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";

    @Bean
    Queue achievementGameRegistrationQueue() {
        return QueueBuilder.durable(GAME_REGISTRATION_FOR_ACHIEVEMENTS_QUEUE).build();
    }

    @Bean
    Binding bindGameRegistrationToAchievements(Queue achievementGameRegistrationQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(achievementGameRegistrationQueue)
                .to(gamePlatformExchange)
                .with(GAME_REGISTERED_ROUTING_KEY);
    }
}
