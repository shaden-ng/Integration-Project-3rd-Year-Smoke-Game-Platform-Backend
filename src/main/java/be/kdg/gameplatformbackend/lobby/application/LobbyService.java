package be.kdg.gameplatformbackend.lobby.application;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.games.infrastructure.events.GameEventListener;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.infrastructure.events.LobbyEventPublisher;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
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

    private static final Logger logger = LoggerFactory.getLogger(GameEventListener.class);

    public LobbyService(LobbyRepository lobbyRepository, MatchService matchService,
                        PlayerApi playerApi,
                        GameApi gameApi,
                        LobbyEventPublisher lobbyEventPublisher) {
        this.lobbyRepository = lobbyRepository;
        this.matchService = matchService;
        this.playerApi = playerApi;
        this.gameApi = gameApi;
        this.lobbyEventPublisher = lobbyEventPublisher;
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

        return lobbyRepository.createLobby(lobby);
    }

    public Lobby joinLobby(LobbyId lobbyId, PlayerId playerId) {
        PlayerInfo playerInfo = playerApi.getPlayerInfo(playerId);

        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (lobby.getState() != LobbyState.WAITING) {
            throw new IllegalArgumentException("Lobby is not open for joining");
        }

        if (!playerApi.playerOwnsGame(playerId, lobby.getGameId())) {
            throw new IllegalArgumentException("Player does not own this game");
        }

        lobby.addPlayer(playerId, playerInfo.userName(), playerInfo.profilePicture());
        return lobbyRepository.saveLobby(lobby);
    }

    public Lobby leaveLobby(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        lobby.removePlayer(playerId);

        if (lobby.getPlayers().isEmpty()) {
            //TODO IMPORTANT stuur naar games dat die verwijderd moeten worden
            lobbyRepository.deleteLobby(lobbyId);
            return lobby;
        }


        if (lobby.isPlayerHost(playerId)) {
            LobbyPlayer newHost = lobby.getPlayers().getFirst();
            lobby.changeHost(newHost.getPlayerId());
        }

            return lobbyRepository.saveLobby(lobby);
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

        lobby.startGame();

        Lobby savedLobby = lobbyRepository.saveLobby(lobby);

        lobbyEventPublisher.publishStartGameRequest(savedLobby);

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