package be.kdg.gameplatformbackend.games.infrastructure.events;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.ChatApi;
import be.kdg.gameplatformbackend.chat.ChatInfo;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.games.application.GameService;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.lobby.application.LobbyService;
import be.kdg.gameplatformbackend.lobby.application.MatchService;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import be.kdg.gameplatformbackend.lobby.domain.Match;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Component
public class GameEventListener {
//TODO voldoet aan bounded context requirements?
    private static final Logger logger = LoggerFactory.getLogger(GameEventListener.class);

    private final GameService gameService;
    private final LobbyService lobbyService;
    private final MatchService matchService;
    private final ChatApi chatApi;

    public GameEventListener(GameService gameService, LobbyService lobbyService, MatchService matchService, ChatApi chatApi) {
        this.gameService = gameService;
        this.lobbyService = lobbyService;
        this.matchService = matchService;
        this.chatApi = chatApi;
    }

    @RabbitListener(queues = RabbitMQTopology.GAME_REGISTRATION_QUEUE)
    public void handleGameRegistered(GameRegisteredEvent event) {
        logger.info("Received GameRegisteredEvent for: {}", event.gameName());

        try {
            if (event.catalogGameId() == null) {
                logger.error("Received GameRegisteredEvent with null catalogGameId for game: {}", event.gameName());
                return;
            }

            gameService.registerGame(
                new GameId(event.catalogGameId()),
                    event.gameName(),
                    event.gameDescription(),
                    event.price(),
                    event.gameServiceUrl(),
                    event.minPlayers(),
                    event.maxPlayers(),
                    event.bannerImage(),
                    event.displayImage(),
                    event.screenshots(),
                    event.requirements(),
                    event.features(),
                    event.developer(),
                    event.releaseDate()
            );
            logger.info("Successfully registered game: {}", event.gameName());
        } catch (Exception e) {
            logger.error("Failed to register game: {}", e.getMessage(), e);
        }
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames() {

        List<GameDto> responses = gameService.getAllGames().stream()
                .map(GameDto::from)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @RabbitListener(queues = RabbitMQTopology.GAME_STARTED_QUEUE)
    public void handleGameStarted(GameStartedEvent event) {
        logger.info("Received a GameStarted event for a game instance of: {}", event.gameInstanceId());

        if (event.lobbyId() == null) {
            matchService.createMatchWithoutLobby(
                    event.gameInstanceId(),
                    event.timestamp()
            );
            return;
        }

        try {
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

    @RabbitListener(queues = RabbitMQTopology.GAME_FINISHED_QUEUE)
    public void handleGameFinished(GameFinishedEvent event) {

        logger.info("Received a GameFinished event for a game instance of: {}; Result of game: {}",
                event.gameInstanceId(), event.gameEndResult());

        try {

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