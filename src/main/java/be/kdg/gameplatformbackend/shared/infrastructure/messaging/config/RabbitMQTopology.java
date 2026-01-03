package be.kdg.gameplatformbackend.shared.infrastructure.messaging.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String EXCHANGE = "game-platform-exchange";

    @Bean
    TopicExchange gamePlatformExchange() {
        return new TopicExchange(EXCHANGE);
    }
}
