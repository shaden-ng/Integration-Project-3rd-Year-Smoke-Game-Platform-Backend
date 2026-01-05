package be.kdg.gameplatformbackend.lobby.infrastructure.messaging.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LobbyRabbitMQTopology {

    public static final String GAME_STARTED_QUEUE = "platform.game.started";
    public static final String GAME_FINISHED_QUEUE = "platform.game.finished";

    public static final String GAME_STARTED_ROUTING_KEY = "game.started";
    public static final String GAME_FINISHED_ROUTING_KEY = "game.finished";
    public static final String START_GAME_REQUEST_ROUTING_KEY = "lobby.game.start";
    public static final String CANCEL_GAME_REQUEST_ROUTING_KEY = "lobby.game.cancel";

    @Bean
    Queue gameStartedQueue() {
        return QueueBuilder.durable(GAME_STARTED_QUEUE).build();
    }

    @Bean
    Queue gameFinishedQueue() {
        return QueueBuilder.durable(GAME_FINISHED_QUEUE).build();
    }

    @Bean
    Binding bindGameStartedToLobby(Queue gameStartedQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(gameStartedQueue)
                .to(gamePlatformExchange)
                .with(GAME_STARTED_ROUTING_KEY);
    }

    @Bean
    Binding bindGameFinishedToLobby(Queue gameFinishedQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(gameFinishedQueue)
                .to(gamePlatformExchange)
                .with(GAME_FINISHED_ROUTING_KEY);
    }
}
