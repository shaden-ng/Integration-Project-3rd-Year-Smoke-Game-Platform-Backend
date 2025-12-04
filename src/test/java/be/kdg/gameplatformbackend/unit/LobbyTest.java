package be.kdg.gameplatformbackend.unit;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class LobbyTest {

    private LobbyId lobbyId;
    private GameId gameId;
    private PlayerId hostId;
    private PlayerId playerId2;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        gameId = new GameId(UUID.randomUUID());
        hostId = new PlayerId(UUID.randomUUID());
        playerId2 = new PlayerId(UUID.randomUUID());
    }

    @Test
    void newLobby_IsCreatedWithWaitingStateAndHost() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");

        assertNotNull(lobby);
        assertEquals(lobbyId, lobby.getId());
        assertEquals(gameId, lobby.getGameId());
        assertEquals(LobbyState.WAITING, lobby.getState());
        assertEquals(hostId, lobby.getHost());
        assertEquals(1, lobby.getPlayers().size());
        assertTrue(lobby.getPlayer(hostId).isPresent());
    }

    @Test
    void addPlayer_addsNewPlayer() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.addPlayer(playerId2, "Player2", "p2.jpg");

        assertEquals(2, lobby.getPlayers().size());
        assertTrue(lobby.getPlayer(playerId2).isPresent());
    }

    @Test
    void addPlayer_throwsExceptionWhenPlayerAlreadyInLobby() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");

        assertThrows(IllegalArgumentException.class, () -> lobby.addPlayer(hostId, "HostName", "hostPic.jpg"));
    }

    @Test
    void removePlayer_removesExistingPlayer() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.addPlayer(playerId2, "Player2", "p2.jpg");

        lobby.removePlayer(playerId2);

        assertEquals(1, lobby.getPlayers().size());
        assertFalse(lobby.getPlayer(playerId2).isPresent());
    }

    @Test
    void setPlayerReady_updatesReadinessStatus() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");

        lobby.setPlayerReady(hostId, true);
        assertTrue(lobby.getPlayer(hostId).orElseThrow().isReady());

        lobby.setPlayerReady(hostId, false);
        assertFalse(lobby.getPlayer(hostId).orElseThrow().isReady());
    }

    @Test
    void allPlayersReady_returnsFalseWhenNotAllReady() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.addPlayer(playerId2, "Player2", "p2.jpg");

        assertFalse(lobby.allPlayersReady());
    }

    @Test
    void allPlayersReady_returnsTrueWhenAllReady() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.addPlayer(playerId2, "Player2", "p2.jpg");

        lobby.setPlayerReady(hostId, true);
        lobby.setPlayerReady(playerId2, true);

        assertTrue(lobby.allPlayersReady());
    }

    @Test
    void isPlayerHost_returnsTrueForHost() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        assertTrue(lobby.isPlayerHost(hostId));
    }

    @Test
    void isPlayerHost_returnsFalseForNonHost() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        assertFalse(lobby.isPlayerHost(playerId2));
    }

    @Test
    void startGame_changesStateToInProgress() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.startGame();
        assertEquals(LobbyState.IN_PROGRESS, lobby.getState());
    }

    @Test
    void startGame_throwsExceptionWhenNotInWaitingState() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.startGame();
        assertThrows(IllegalArgumentException.class, lobby::startGame);
    }

    @Test
    void finishGame_changesStateToFinished() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.startGame();
        lobby.finishGame();
        assertEquals(LobbyState.FINISHED, lobby.getState());
    }

    @Test
    void finishGame_throwsExceptionWhenNotInInProgressState() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        assertThrows(IllegalArgumentException.class, lobby::finishGame);
    }

    @Test
    void cancelGame_changesStateToCancelled() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.cancelGame();
        assertEquals(LobbyState.CANCELLED, lobby.getState());
    }

    @Test
    void cancelGame_throwsExceptionWhenFinished() {
        Lobby lobby = new Lobby(lobbyId, gameId, hostId, "HostName", "hostPic.jpg");
        lobby.startGame();
        lobby.finishGame();
        // Current state is FINISHED
        assertThrows(IllegalArgumentException.class, lobby::cancelGame);
    }
}