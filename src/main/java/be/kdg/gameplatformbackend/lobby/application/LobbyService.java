package be.kdg.gameplatformbackend.lobby.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.ChatApi;
import be.kdg.gameplatformbackend.chat.ChatInfo;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.infrastructure.messaging.LobbyEventPublisher;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.AnalyticsEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final MatchService matchService;
    private final PlayerApi playerApi;
    private final GameApi gameApi;
    private final LobbyEventPublisher lobbyEventPublisher;
    private final ChatApi chatApi;
    private final AnalyticsEventPublisher analyticsEventPublisher;

    private static final Logger logger = LoggerFactory.getLogger(LobbyService.class);

    public LobbyService(LobbyRepository lobbyRepository, MatchService matchService,
                        PlayerApi playerApi,
                        GameApi gameApi,
                        LobbyEventPublisher lobbyEventPublisher, ChatApi chatApi,
                        AnalyticsEventPublisher analyticsEventPublisher) {
        this.lobbyRepository = lobbyRepository;
        this.matchService = matchService;
        this.playerApi = playerApi;
        this.gameApi = gameApi;
        this.lobbyEventPublisher = lobbyEventPublisher;
        this.chatApi = chatApi;
        this.analyticsEventPublisher = analyticsEventPublisher;
    }

    public Lobby createLobby(PlayerId playerId, GameId gameId) {
        PlayerInfo playerInfo = playerApi.getPlayerInfo(playerId);

        gameApi.validateGameExists(gameId);

        if (!playerApi.playerOwnsGame(playerId, gameId)) {
            throw new IllegalArgumentException("Player does not own this game");
        }

        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                playerId,
                playerInfo.userName(),
                playerInfo.profilePicture()
        );

        chatApi.createLobbyChatRoom(
                lobby.getId(),
                List.of(playerId)
        );

        Lobby savedLobby = lobbyRepository.createLobby(lobby);

        // Analytics: publish lobby created event
        try {
            var gameInfo = gameApi.getGameInfo(gameId);
            analyticsEventPublisher.publishLobbyCreated(
                    savedLobby.getId().id(),           // UUID
                    savedLobby.getGameId().id(),       // UUID
                    gameInfo.name(),                   // String - game name
                    playerId.id(),                     // UUID - host player id
                    gameInfo.minPlayers(),             // int
                    gameInfo.maxPlayers(),             // int
                    false,                             // boolean - isPrivate (assume false for now)
                    null                               // String - inviteCode (null for now)
            );
        } catch (Exception e) {
            logger.warn("Failed to publish lobby created analytics for lobby {}: {}", savedLobby.getId().id(), e.getMessage());
        }

        return savedLobby;
    }

    public Lobby joinLobby(LobbyId lobbyId, PlayerId playerId) {

        PlayerInfo playerInfo = playerApi.getPlayerInfo(playerId);

        ChatInfo chatInfo = chatApi.getChatRoomByLobbyId(lobbyId);

        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (lobby.getState() != LobbyState.WAITING) {
            throw new IllegalArgumentException("Lobby is not open for joining");
        }

        if (!playerApi.playerOwnsGame(playerId, lobby.getGameId())) {
            throw new IllegalArgumentException("Player does not own this game");
        }

        lobby.addPlayer(playerId, playerInfo.userName(), playerInfo.profilePicture());

        chatApi.addParticipant(new ChatRoomId(chatInfo.chatRoomId()),playerId);

        chatApi.sendSystemMessage(
                lobbyId,
                playerInfo.userName() + " joined the lobby"
        );

        Lobby savedLobby = lobbyRepository.saveLobby(lobby);

        // Analytics: publish lobby player joined event
        try {
            var gameInfo = gameApi.getGameInfo(savedLobby.getGameId());
            analyticsEventPublisher.publishLobbyPlayerJoined(
                    lobbyId.id(),                      // UUID - lobby id
                    savedLobby.getGameId().id(),       // UUID - game id
                    gameInfo.name(),                   // String - game name
                    playerId.id(),                     // UUID - player id
                    playerInfo.userName(),             // String - display name
                    savedLobby.getPlayers().size(),    // int - current player count
                    gameInfo.maxPlayers(),             // int - max players
                    0L                                 // long - wait time (0 as not calculated)
            );
        } catch (Exception e) {
            logger.warn("Failed to publish lobby player joined analytics for lobby {} and player {}: {}", 
                    lobbyId.id(), playerId.id(), e.getMessage());
        }

        return savedLobby;
    }

    public void leaveLobby(LobbyId lobbyId, PlayerId playerId) {

        PlayerInfo playerInfo = playerApi.getPlayerInfo(playerId);

        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        lobby.removePlayer(playerId);

        chatApi.sendSystemMessage(
               lobbyId,
                playerInfo.userName() + " left the lobby"
        );

        if (lobby.getPlayers().isEmpty()) {
            //TODO IMPORTANT stuur naar games dat die verwijderd moeten worden
            lobbyRepository.deleteLobby(lobbyId);
            return;
        }


        if (lobby.isPlayerHost(playerId)) {
            LobbyPlayer newHost = lobby.getPlayers().getFirst();
            lobby.changeHost(newHost.getPlayerId());
        }

        lobbyRepository.saveLobby(lobby);
    }


    public Lobby setPlayerReady(LobbyId lobbyId, PlayerId playerId, boolean ready) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        lobby.setPlayerReady(playerId, ready);
        return lobbyRepository.saveLobby(lobby);
    }

    public Lobby startGame(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (!lobby.isPlayerHost(playerId)) {
            throw new IllegalArgumentException("Only lobby host can start the game");
        }

        if (!lobby.allPlayersReady()) {
            throw new IllegalArgumentException("Not all players are ready");
        }

        var gameInfo = gameApi.getGameInfo(lobby.getGameId());
        lobby.fillWithAiPlayers(gameInfo.minPlayers(), gameInfo.maxPlayers());

        lobby.startGame();

        Lobby savedLobby = lobbyRepository.saveLobby(lobby);

        lobbyEventPublisher.publishStartGameRequest(savedLobby);

        // Analytics: publish game started event
        try {
            var playerIds = savedLobby.getPlayers().stream()
                    .map(player -> player.getPlayerId().id())
                    .toList();
            
            int aiPlayerCount = (int) savedLobby.getPlayers().stream()
                    .filter(player -> player.getPlayerType() == PlayerType.AI)
                    .count();
            
            analyticsEventPublisher.publishGameStarted(
                    savedLobby.getGameId().id(),       // UUID gameId
                    gameInfo.name(),                   // String gameName
                    savedLobby.getId().id(),           // UUID lobbyId
                    playerId.id(),                     // UUID hostPlayerId
                    playerIds,                         // List<UUID> playerIds
                    aiPlayerCount,                     // int aiPlayerCount
                    "STANDARD",                        // String gameMode
                    savedLobby.getCreatedAt()          // LocalDateTime lobbyCreatedAt
            );
        } catch (Exception e) {
            logger.warn("Failed to publish game.started analytics event for lobby {}: {}", lobbyId.id(), e.getMessage());
        }

        return savedLobby;
    }

    public Lobby finishGame(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (!lobby.isPlayerHost(playerId)) {
            throw new IllegalArgumentException("Only lobby host can finish the game");
        }

        lobby.finishGame();
        return lobbyRepository.saveLobby(lobby);
    }

    public Lobby cancelGame(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (!lobby.isPlayerHost(playerId)) {
            throw new IllegalArgumentException("Only lobby host can cancel the game");
        }

        lobby.cancelGame();
        return lobbyRepository.saveLobby(lobby);
    }

    @Transactional(readOnly = true)
    public Lobby getLobbyDetails(LobbyId lobbyId) {
        return lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));
    }

    @Transactional(readOnly = true)
    public List<Lobby> getAvailableLobbies(GameId gameId) {
        List<Lobby> lobbies = gameId != null
                ? lobbyRepository.findByGameId(gameId)
                : lobbyRepository.findByState(LobbyState.WAITING);

        return lobbies.stream()
                .filter(lobby -> lobby.getState() == LobbyState.WAITING)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Lobby> getPlayerLobbies(PlayerId playerId) {
        return lobbyRepository.findByState(LobbyState.WAITING).stream()
                .filter(lobby -> lobby.getPlayers().stream()
                        .anyMatch(p -> p.getPlayerId().equals(playerId)))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<Lobby> getPlayerInProgressLobby(PlayerId playerId) {
        return lobbyRepository.findByState(LobbyState.IN_PROGRESS).stream()
                .filter(lobby -> lobby.getPlayers().stream()
                        .anyMatch(p -> p.getPlayerId().equals(playerId)))
                .findFirst();
    }

    public void closeLobby(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (!lobby.isPlayerHost(playerId)) {
            throw new IllegalArgumentException("Only lobby host can close the lobby");
        }

        lobbyRepository.deleteLobby(lobbyId);
    }


    public void closeLobbyAfterGame(LobbyId lobbyId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        lobby.finishGame();
        lobbyRepository.saveLobby(lobby);

        try {
            ChatInfo chatInfo = chatApi.getChatRoomByLobbyId(lobbyId);
            chatApi.closeChatRoom(new ChatRoomId(chatInfo.chatRoomId()));
        } catch (NotFoundException e) {
            logger.warn("No lobby chat room found for lobby {}", lobbyId.id());
        }

        try {
            chatApi.closeMatchChatRoom(lobbyId);
        } catch (NotFoundException e) {
            logger.warn("No match chat room found for lobby {}", lobbyId.id());
        }

        lobbyRepository.deleteLobby(lobbyId);
    }


    @Transactional
    public void abandonMatch(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseGet(() -> {
                    logger.info("Lobby {} not found when player {} tried to leave", lobbyId, playerId);
                    return null;
                });

        if (lobby == null) {
            return;
        }

        boolean isHost = lobby.isPlayerHost(playerId);

        lobby.removePlayer(playerId);

        if (lobby.getState() == LobbyState.IN_PROGRESS) {
            lobby.cancelGame();

            try {
                matchService.getMatchByLobbyId(lobbyId).ifPresent(match -> {
                    if (match.getStatus() == GameStatus.IN_PROGRESS) {
                        matchService.cancelMatch(match.getId());
                    }
                });
            } catch (Exception e) {
                logger.error("Could not cancel match {}: {}", lobbyId, e.getMessage(), e);
            }

            if (lobby.getPlayers().isEmpty() || isHost) {
                lobbyRepository.deleteLobby(lobbyId);
                logger.info("Lobby was {} deleted after player {} left", lobbyId, playerId);
            } else {
                lobbyRepository.saveLobby(lobby);
            }
        }
    }
}