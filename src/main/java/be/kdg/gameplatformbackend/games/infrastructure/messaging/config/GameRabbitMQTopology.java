package be.kdg.gameplatformbackend.games.infrastructure.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameRabbitMQTopology {

    public static final String EXCHANGE = "game-platform-exchange";

    public static final String GAME_REGISTRATION_QUEUE = "platform.game.registration";

    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";


    @Bean
    TopicExchange gamePlatformExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue gameRegistrationQueue() {
        return QueueBuilder.durable(GAME_REGISTRATION_QUEUE).build();
    }

    @Bean
    Binding bindGameRegistration(Queue gameRegistrationQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(gameRegistrationQueue)
                .to(gamePlatformExchange)
                .with(GAME_REGISTERED_ROUTING_KEY);
    }
}
