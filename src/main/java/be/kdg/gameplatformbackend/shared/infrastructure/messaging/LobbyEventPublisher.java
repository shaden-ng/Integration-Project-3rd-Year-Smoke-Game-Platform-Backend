package be.kdg.gameplatformbackend.shared.infrastructure.messaging;

import be.kdg.gameplatformbackend.lobby.domain.Lobby;
import be.kdg.gameplatformbackend.shared.infrastructure.messaging.config.RabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.messaging.events.StartGameRequestEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class LobbyEventPublisher {
    private static final Logger logger = LoggerFactory.getLogger(LobbyEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public LobbyEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStartGameRequest(Lobby lobby) {
        StartGameRequestEvent event = new StartGameRequestEvent(
            lobby.getId().id(),
            lobby.getGameId().id(),
            lobby.getPlayers().stream()
                .map(p -> p.getPlayerId().id())
                .toList()
        );

        logger.info("Publishing StartGameRequest for lobbyID {} with gameID {} and {} players",
                    lobby.getId().id(), lobby.getGameId().id(), lobby.getPlayers().size());

        rabbitTemplate.convertAndSend(
            RabbitMQTopology.EXCHANGE,
            RabbitMQTopology.GAME_STARTED_ROUTING_KEY,
            event
        );

    }
}