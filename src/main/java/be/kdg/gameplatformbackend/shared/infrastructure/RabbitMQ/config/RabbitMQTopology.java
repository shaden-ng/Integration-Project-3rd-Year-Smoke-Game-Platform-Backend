package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String EXCHANGE = "game-platform-exchange";

    public static final String GAME_REGISTRATION_QUEUE = "platform.game.registration";
    public static final String GAME_STARTED_QUEUE = "platform.game.started";
    public static final String GAME_FINISHED_QUEUE = "platform.game.finished";

    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";
    public static final String START_GAME_REQUEST_ROUTING_KEY = "lobby.game.start";
    public static final String GAME_STARTED_ROUTING_KEY = "game.started";
    public static final String GAME_FINISHED_ROUTING_KEY = "game.finished";

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    // QUEUES - Platform listens to these
    @Bean
    Queue gameRegistrationQueue() {
        return QueueBuilder.durable(GAME_REGISTRATION_QUEUE).build();
    }

    @Bean
    Queue gameStartedQueue() {
        return QueueBuilder.durable(GAME_STARTED_QUEUE).build();
    }

    @Bean
    Queue gameFinishedQueue() {
        return QueueBuilder.durable(GAME_FINISHED_QUEUE).build();
    }

    // BINDINGS - Connect queues to routing keys
    @Bean
    Binding bindGameRegistration(Queue gameRegistrationQueue, TopicExchange exchange) {
        return BindingBuilder.bind(gameRegistrationQueue)
                .to(exchange)
                .with(GAME_REGISTERED_ROUTING_KEY);
    }

    @Bean
    Binding bindGameStarted(Queue gameStartedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(gameStartedQueue)
                .to(exchange)
                .with(GAME_STARTED_ROUTING_KEY);
    }

    @Bean
    Binding bindGameFinished(Queue gameFinishedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(gameFinishedQueue)
                .to(exchange)
                .with(GAME_FINISHED_ROUTING_KEY);
    }
}