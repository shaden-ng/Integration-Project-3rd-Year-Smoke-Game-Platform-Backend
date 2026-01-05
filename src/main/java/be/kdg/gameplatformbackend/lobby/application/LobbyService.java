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

    private static final Logger logger = LoggerFactory.getLogger(LobbyService.class);

    public LobbyService(LobbyRepository lobbyRepository, MatchService matchService,
                        PlayerApi playerApi,
                        GameApi gameApi,
                        LobbyEventPublisher lobbyEventPublisher, ChatApi chatApi) {
        this.lobbyRepository = lobbyRepository;
        this.matchService = matchService;
        this.playerApi = playerApi;
        this.gameApi = gameApi;
        this.lobbyEventPublisher = lobbyEventPublisher;
        this.chatApi = chatApi;
    }

    public Lobby createLobby(PlayerId playerId, GameId gameId) {

        if (!playerApi.playerExists(playerId)) {
            throw new IllegalArgumentException(
                    "Failed to create lobby: Player " + playerId.id() + " is not registered on the platform");
        }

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

        return lobbyRepository.createLobby(lobby);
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

        return lobbyRepository.saveLobby(lobby);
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

            try {
                matchService.getMatchByLobbyId(lobbyId).ifPresent(match -> {
                    if (match.getStatus() == GameStatus.IN_PROGRESS) {
                        lobbyEventPublisher.publishCancelGameRequest(
                                lobbyId.id(),
                                match.getGameInstanceId(),
                                "LOBBY_EMPTY"
                        );
                        matchService.cancelMatch(match.getId());
                    }
                });
            } catch (Exception e) {
                logger.error("Could not cancel match {}: {}", lobbyId, e.getMessage(), e);
            }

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

        // this is to check if game uses direct URL (hardcoded game instance URL)
        if (gameInfo.isDirectUrl()) {
            // then we extract the game instance ID from URL pattern: */game/{uuid}
            Optional<UUID> gameInstanceId = extractGameInstanceIdFromUrl(gameInfo.gameServiceUrl());

            if (gameInstanceId.isPresent()) {
                logger.info("Direct URL game detected for lobby {}. Creating match immediately with gameInstanceId: {}",
                        lobbyId, gameInstanceId.get());
                matchService.createMatch(lobbyId, playerId, gameInstanceId.get(), java.time.LocalDateTime.now());

                try {
                    List<PlayerId> playerIds = savedLobby.getPlayers().stream()
                            .map(LobbyPlayer::getPlayerId)
                            .toList();

                    chatApi.createMatchChatRoom(lobbyId, playerIds);
                    logger.info("Successfully created match chat room for direct URL game lobby {}", lobbyId.id());
                } catch (Exception chatException) {
                    logger.error("Failed to create match chat room for direct URL game lobby {}: {}",
                            lobbyId.id(), chatException.getMessage(), chatException);
                }

            } else {
                logger.error("Direct URL game but failed to extract gameInstanceId from URL: {}", gameInfo.gameServiceUrl());
                throw new IllegalArgumentException("Invalid direct URL game configuration - could not extract game instance ID");
            }
        } else {
            logger.info("RabbitMQ-based game detected for lobby {}. Publishing start game request.", lobbyId);
            lobbyEventPublisher.publishStartGameRequest(savedLobby);
        }

        return savedLobby;
    }

    private Optional<UUID> extractGameInstanceIdFromUrl(String url) {
        if (url == null || !url.contains("/game/")) {
            return Optional.empty();
        }

        try {

            int gameIndex = url.indexOf("/game/");
            String afterGame = url.substring(gameIndex + 6);

            // remove any trailing path or query parameters
            String uuidStr = afterGame.split("[/?#]")[0];

            return Optional.of(UUID.fromString(uuidStr));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to extract UUID from game URL: {}", url, e);
            return Optional.empty();
        }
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

        // Send cancel request to external game if match is in progress
        try {
            matchService.getMatchByLobbyId(lobbyId).ifPresent(match -> {
                if (match.getStatus() == GameStatus.IN_PROGRESS) {
                    lobbyEventPublisher.publishCancelGameRequest(
                            lobbyId.id(),
                            match.getGameInstanceId(),
                            "HOST_CANCELLED"
                    );
                    matchService.cancelMatch(match.getId());
                }
            });
        } catch (Exception e) {
            logger.error("Could not cancel match {}: {}", lobbyId, e.getMessage(), e);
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
                        // Send cancel request to external game
                        lobbyEventPublisher.publishCancelGameRequest(
                                lobbyId.id(),
                                match.getGameInstanceId(),
                                "PLAYER_ABANDONED"
                        );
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