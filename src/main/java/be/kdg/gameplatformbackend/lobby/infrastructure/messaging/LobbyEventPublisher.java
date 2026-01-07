package be.kdg.gameplatformbackend.lobby.infrastructure.messaging;

import be.kdg.gameplatformbackend.lobby.domain.Lobby;
import be.kdg.gameplatformbackend.lobby.domain.LobbyPlayer;
import be.kdg.gameplatformbackend.lobby.infrastructure.messaging.config.LobbyRabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.CancelGameRequestEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.StartGameRequestEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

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
                        .map(LobbyPlayer::getUserName)
                        .toList(),
                lobby.getPlayers().stream()
                        .map(p -> p.getPlayerId().id())
                        .toList(),
                lobby.getPlayers().stream()
                        .map(p -> p.getPlayerType().name())
                        .toList()
        );

        logger.info("Publishing StartGameRequest for lobbyID {} with gameID {} and {} players",
                    lobby.getId().id(), lobby.getGameId().id(), lobby.getPlayers().size());

        rabbitTemplate.convertAndSend(
            RabbitMQTopology.EXCHANGE,
            LobbyRabbitMQTopology.START_GAME_REQUEST_ROUTING_KEY,
            event
        );

    }

    public void publishCancelGameRequest(UUID lobbyId, UUID gameInstanceId, String reason) {
        CancelGameRequestEvent event = new CancelGameRequestEvent(
                lobbyId,
                gameInstanceId,
                reason
        );

        logger.info("Publishing CancelGameRequest for lobbyId {} with gameInstanceId {} due to: {}",
                lobbyId, gameInstanceId, reason);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.EXCHANGE,
                LobbyRabbitMQTopology.CANCEL_GAME_REQUEST_ROUTING_KEY,
                event
        );
    }
}