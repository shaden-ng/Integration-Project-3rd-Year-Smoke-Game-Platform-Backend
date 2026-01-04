package be.kdg.gameplatformbackend.lobby.infrastructure.messaging;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.achievement.application.AchievementService;
import be.kdg.gameplatformbackend.chat.ChatApi;
import be.kdg.gameplatformbackend.chat.ChatInfo;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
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
            if (event.lobbyId() == null) {
                lobbyService.createLobby(new PlayerId(event.playerIds().getFirst()), new GameId(event.catalogGameId()) );
                return;
            }
            var lobby = lobbyService.getLobbyDetails(new LobbyId(event.lobbyId()));
            matchService.createMatch(
                    new LobbyId(event.lobbyId()),
                    lobby.getHost(),
                    event.gameInstanceId(),
                    event.timestamp()
            );

            List<PlayerId> playerIds = event.playerIds().stream()
                    .map(PlayerId::new)
                    .toList();

            chatApi.createMatchChatRoom(
                    new LobbyId(event.lobbyId()),
                    playerIds
            );

            logger.info("Successfully created a match and chat room for lobby {} with game instance {}", event.lobbyId(), event.gameInstanceId());
        } catch (Exception e) {
            logger.error("Failed to create a match for lobby {}: {}", event.lobbyId(), e.getMessage(), e);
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

            Match match = matchService.getMatchByLobbyId(new LobbyId(event.lobbyId()))
                    .orElseThrow(() -> new IllegalArgumentException("No match found for lobby: " + event.lobbyId()));
            matchService.finishMatch(match.getId());

            try {
                ChatInfo matchChatRoom = chatApi.getChatRoomByLobbyId(
                        new LobbyId(event.lobbyId())
                );
                chatApi.closeChatRoom(new ChatRoomId(matchChatRoom.chatRoomId()));
                logger.info("Closed match chat room for lobby {}", event.lobbyId());
            } catch (NotFoundException e) {
                logger.warn("No match chat room found for lobby {}", event.lobbyId());
            }

            lobbyService.closeLobbyAfterGame(new LobbyId(event.lobbyId()));
            logger.info("Successfully closed lobby {} after game finished!", event.lobbyId());

        } catch (Exception e) {
            logger.error("Failed to close lobby with ID {{}}: {}", event.lobbyId(), e.getMessage(), e);
        }
    }
}
