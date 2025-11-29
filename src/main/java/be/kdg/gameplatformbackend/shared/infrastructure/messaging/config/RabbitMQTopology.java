package be.kdg.gameplatformbackend.shared.infrastructure.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String EXCHANGE = "game-platform-exchange";

    public static final String GAME_REGISTRATION_QUEUE = "platform.game.registration";
    public static final String GAME_STATUS_QUEUE = "platform.game.status";

    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";
    public static final String GAME_STARTED_ROUTING_KEY = "game.started";
    public static final String GAME_FINISHED_ROUTING_KEY = "game.finished";


    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue gameRegistrationQueue() {
        return QueueBuilder.durable(GAME_REGISTRATION_QUEUE).build();
    }

    @Bean
    Queue gameStatusQueue() {
        return QueueBuilder.durable(GAME_STATUS_QUEUE).build();
    }

    @Bean
    Binding bindGameRegistration(Queue gameRegistrationQueue, TopicExchange gameEventsExchange) {
        return BindingBuilder.bind(gameRegistrationQueue)
                .to(gameEventsExchange)
                .with(GAME_REGISTERED_ROUTING_KEY);
    }

    @Bean
    Binding bindGameStarted(Queue gameStatusQueue, TopicExchange gameEventsExchange) {
        return BindingBuilder.bind(gameStatusQueue)
                .to(gameEventsExchange)
                .with(GAME_STARTED_ROUTING_KEY);
    }

    @Bean
    Binding bindGameFinished(Queue gameStatusQueue, TopicExchange gameEventsExchange) {
        return BindingBuilder.bind(gameStatusQueue)
                .to(gameEventsExchange)
                .with(GAME_FINISHED_ROUTING_KEY);
    }

}
