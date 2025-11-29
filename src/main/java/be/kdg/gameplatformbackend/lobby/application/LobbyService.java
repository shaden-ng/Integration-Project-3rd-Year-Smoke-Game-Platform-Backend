package be.kdg.gameplatformbackend.lobby.application;

import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.games.domain.GameRepository;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.LobbyEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final PlayerRepository playerRepository;
    private final GameRepository gameRepository;
    private final LibraryItemRepository libraryItemRepository;
    private final LobbyEventPublisher lobbyEventPublisher;

    public LobbyService(LobbyRepository lobbyRepository,
                        PlayerRepository playerRepository,
                        GameRepository gameRepository,
                        LibraryItemRepository libraryItemRepository,
                        LobbyEventPublisher lobbyEventPublisher) {
        this.lobbyRepository = lobbyRepository;
        this.playerRepository = playerRepository;
        this.gameRepository = gameRepository;
        this.libraryItemRepository = libraryItemRepository;
        this.lobbyEventPublisher = lobbyEventPublisher;
    }

    public Lobby createLobby(PlayerId playerId, GameId gameId) {
        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        gameRepository.getGameById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found: " + gameId));

        if (!playerOwnsGame(playerId, gameId)) {
            throw new IllegalArgumentException("Player does not own this game");
        }

        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                playerId,
                player.getUserName(),
                player.getProfilePicture()
        );

        return lobbyRepository.createLobby(lobby);
    }

    public Lobby joinLobby(LobbyId lobbyId, PlayerId playerId) {
        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (lobby.getState() != LobbyState.WAITING) {
            throw new IllegalArgumentException("Lobby is not open for joining");
        }

        if (!playerOwnsGame(playerId, lobby.getGameId())) {
            throw new IllegalArgumentException("Player does not own this game");
        }

        lobby.addPlayer(playerId, player.getUserName(), player.getProfilePicture());
        return lobbyRepository.saveLobby(lobby);
    }

    private boolean playerOwnsGame(PlayerId playerId, GameId gameId) {

        try {
            return libraryItemRepository.existsByPlayerIdAndGameId(playerId, gameId);
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to verify game ownership");
        }
    }

    public Lobby leaveLobby(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        lobby.removePlayer(playerId);

        if (lobby.getPlayers().isEmpty()) {
            lobbyRepository.deleteLobby(lobbyId);
            return lobby;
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
}