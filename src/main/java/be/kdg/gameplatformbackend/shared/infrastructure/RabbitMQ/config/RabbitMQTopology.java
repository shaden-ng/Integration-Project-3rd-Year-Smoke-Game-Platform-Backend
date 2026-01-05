package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {


    public static final String EXCHANGE = "game-platform-exchange";

    public static final String ACHIEVEMENT_REGISTRATION_ROUTING_KEY = "achievement.registration";
    public static final String ACHIEVEMENT_ACQCUIRED_ROUTING_KEY = "achievement.acquired";
    public static final String GAME_MOVE_MADE_ROUTING_KEY = "game.move.made";

    @Bean
    TopicExchange gamePlatformExchange() {
        return new TopicExchange(EXCHANGE);
    }
}
