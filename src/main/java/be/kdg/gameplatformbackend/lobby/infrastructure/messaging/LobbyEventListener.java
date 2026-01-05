package be.kdg.gameplatformbackend.lobby.infrastructure.messaging;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.achievement.application.AchievementService;
import be.kdg.gameplatformbackend.chat.ChatApi;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameFinishedEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameStartedEvent;
import be.kdg.gameplatformbackend.lobby.application.LobbyService;
import be.kdg.gameplatformbackend.lobby.application.MatchService;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import be.kdg.gameplatformbackend.lobby.domain.Match;
import be.kdg.gameplatformbackend.lobby.infrastructure.messaging.config.LobbyRabbitMQTopology;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LobbyEventListener {
    private static final Logger logger = LoggerFactory.getLogger(LobbyEventListener.class);

    private final LobbyService lobbyService;
    private final MatchService matchService;
    private final ChatApi chatApi;
    private final AchievementService achievementService;

    public LobbyEventListener(LobbyService lobbyService, MatchService matchService, ChatApi chatApi, AchievementService achievementService) {
        this.lobbyService = lobbyService;
        this.matchService = matchService;
        this.chatApi = chatApi;
        this.achievementService = achievementService;
    }

    @RabbitListener(queues = LobbyRabbitMQTopology.GAME_STARTED_QUEUE)
    public void handleGameStarted(GameStartedEvent event) {
        logger.info("Received a GameStarted event for a game instance of: {}", event.gameInstanceId());

        try {

            var existingMatch = matchService.getMatchByGameInstanceId(event.gameInstanceId());
            if (existingMatch.isPresent()) {
                logger.info("Match already exists for game instance {}, skipping creation", event.gameInstanceId());
                return;
            }

            LobbyId lobbyId;
            if(event.lobbyId() != null) {
                lobbyId = new LobbyId(event.lobbyId());
            } else {
                // Chess and other external games don't have a lobby yet, so create one
                var createdLobby = lobbyService.createLobby(
                        new PlayerId(event.playerIds().getFirst()),
                        new GameId(event.catalogGameId())
                );
                lobbyId = createdLobby.getId();
            }

            var lobby = lobbyService.getLobbyDetails(lobbyId);
            matchService.createMatch(
                    lobbyId,
                    lobby.getHost(),
                    event.gameInstanceId(),
                    event.timestamp()
            );

            List<PlayerId> playerIds = event.playerIds().stream()
                    .map(PlayerId::new)
                    .toList();

            try {
                chatApi.createMatchChatRoom(
                        lobbyId,
                        playerIds
                );
                logger.info("Successfully created a match and chat room for lobby {}", lobbyId.id());
            } catch (Exception chatException) {
                logger.error("Failed to create a match and chat room for lobby {}: {}",
                        lobbyId.id(), chatException.getMessage(), chatException);
            }

            logger.info("Successfully created a match for lobby {} with game instance {}", lobbyId.id(), event.gameInstanceId());
        } catch (Exception e) {
            logger.error("Failed to create a match for game instance {}: {}", event.gameInstanceId(), e.getMessage(), e);
        }
    }

    @RabbitListener(queues = LobbyRabbitMQTopology.GAME_FINISHED_QUEUE)
    public void handleGameFinished(GameFinishedEvent event) {
        logger.info("Received a GameFinished event for a game instance of: {}; Result of game: {}",
                event.gameInstanceId(), event.gameEndResult());

        try {

            if (event.winnerId() != null) {
                achievementService.evaluateGameFinishForAchievements(event);
            }

            Match match = matchService.getMatchByGameInstanceId(event.gameInstanceId())
                    .orElseThrow(() -> new IllegalArgumentException("No match found for game instance: " + event.gameInstanceId()));
            matchService.finishMatch(match.getId());

            LobbyId lobbyId = match.getLobbyId();

            try {
                chatApi.closeMatchChatRoom(lobbyId);
                logger.info("Closed match chat room for lobby {}", lobbyId.id());
            } catch (NotFoundException e) {
                logger.warn("No match chat room found for lobby {}: {}", lobbyId.id(), e.getMessage());
            }

            lobbyService.closeLobbyAfterGame(lobbyId);
            logger.info("Successfully closed lobby {} after game finished!", lobbyId.id());

        } catch (Exception e) {
            logger.error("Failed to close lobby for game instance {}: {}", event.gameInstanceId(), e.getMessage(), e);
        }
    }
}
