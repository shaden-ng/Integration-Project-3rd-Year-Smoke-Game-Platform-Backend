package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.account.domain.LibraryItemRepository;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.games.domain.GameRepository;
import be.kdg.gameplatformbackend.lobby.application.LobbyService;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.LobbyEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LobbyServiceIntegrationTest {

    @Mock
    private LobbyRepository lobbyRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private GameRepository gameRepository;
    @Mock
    private LibraryItemRepository libraryItemRepository;
    @Mock
    private LobbyEventPublisher lobbyEventPublisher;

    @InjectMocks
    private LobbyService lobbyService;

    private PlayerId hostId;
    private Player hostPlayer;
    private PlayerId playerId2;
    private Player player2;
    private GameId gameId;
    private LobbyId lobbyId;

    @BeforeEach
    void setUp() {
        hostId = new PlayerId(UUID.randomUUID());
        playerId2 = new PlayerId(UUID.randomUUID());
        gameId = new GameId(UUID.randomUUID());
        lobbyId = new LobbyId(UUID.randomUUID());

        hostPlayer = mock(Player.class);
        player2 = mock(Player.class);

        lenient().when(hostPlayer.getUserName()).thenReturn("HostName");
        lenient().when(hostPlayer.getProfilePicture()).thenReturn("host.png");
        lenient().when(hostPlayer.getId()).thenReturn(hostId);

        lenient().when(player2.getUserName()).thenReturn("PlayerTwo");
        lenient().when(player2.getProfilePicture()).thenReturn("p2.png");
        lenient().when(player2.getId()).thenReturn(playerId2);
    }
    
    //helper method
    private Lobby createTestLobby(LobbyId id, GameId gameId, PlayerId hostId, Player hostPlayer, LobbyState state) {
        Lobby lobby = new Lobby(id, gameId, hostId, hostPlayer.getUserName(), hostPlayer.getProfilePicture());

        if (state == LobbyState.IN_PROGRESS) {
            lobby.startGame();
        } else if (state == LobbyState.FINISHED) {
            lobby.startGame(); 
            lobby.finishGame();
        } else if (state == LobbyState.CANCELLED) {
            lobby.cancelGame(); 
        }
        return lobby;
    }
    
    
    @Test
    void createLobby_success() {
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.of(hostPlayer));
        when(gameRepository.getGameById(any(GameId.class))).thenReturn((Optional) Optional.of(mock(Object.class)));
        when(libraryItemRepository.existsByPlayerIdAndGameId(any(PlayerId.class), any(GameId.class))).thenReturn(true);
        when(lobbyRepository.createLobby(any(Lobby.class))).thenAnswer(i -> i.getArgument(0)); // Return the argument passed to createLobby

        Lobby createdLobby = lobbyService.createLobby(hostId, gameId);

        assertNotNull(createdLobby);
        assertEquals(gameId, createdLobby.getGameId());
        assertEquals(hostId, createdLobby.getHost());
        assertEquals(LobbyState.WAITING, createdLobby.getState());
        assertEquals(1, createdLobby.getPlayers().size());
        verify(lobbyRepository, times(1)).createLobby(any(Lobby.class));
    }

    @Test
    void createLobby_throwsExceptionWhenPlayerNotFound() {
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> lobbyService.createLobby(hostId, gameId));
        verify(lobbyRepository, never()).createLobby(any());
    }

    @Test
    void createLobby_throwsExceptionWhenGameNotFound() {
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.of(hostPlayer));
        when(gameRepository.getGameById(any(GameId.class))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> lobbyService.createLobby(hostId, gameId));
        verify(lobbyRepository, never()).createLobby(any());
    }

    @Test
    void createLobby_throwsExceptionWhenPlayerDoesNotOwnGame() {
        
        when(gameRepository.getGameById(any(GameId.class))).thenReturn((Optional) Optional.of(mock(Object.class)));
        when(libraryItemRepository.existsByPlayerIdAndGameId(any(PlayerId.class), any(GameId.class))).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> lobbyService.createLobby(hostId, gameId));
        verify(lobbyRepository, never()).createLobby(any());
    }

    // --- Join Lobby Tests ---

    @Test
    void joinLobby_success() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));
        when(playerRepository.getPlayerById(playerId2)).thenReturn(Optional.of(player2));
        when(libraryItemRepository.existsByPlayerIdAndGameId(playerId2, gameId)).thenReturn(true);
        when(lobbyRepository.saveLobby(any(Lobby.class))).thenAnswer(i -> i.getArgument(0));

        Lobby updatedLobby = lobbyService.joinLobby(lobbyId, playerId2);

        assertEquals(2, updatedLobby.getPlayers().size());
        assertTrue(updatedLobby.getPlayer(playerId2).isPresent());
        verify(lobbyRepository, times(1)).saveLobby(updatedLobby);
    }


    @Test
    void joinLobby_throwsExceptionWhenPlayerDoesNotOwnGame() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));
        when(playerRepository.getPlayerById(playerId2)).thenReturn(Optional.of(player2));
        when(libraryItemRepository.existsByPlayerIdAndGameId(playerId2, gameId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> lobbyService.joinLobby(lobbyId, playerId2));
    }

    // --- Leave Lobby Tests ---

    @Test
    void leaveLobby_success() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);
        lobby.addPlayer(playerId2, "PlayerTwo", "p2.png");

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.saveLobby(any(Lobby.class))).thenAnswer(i -> i.getArgument(0));

        Lobby updatedLobby = lobbyService.leaveLobby(lobbyId, playerId2);

        assertEquals(1, updatedLobby.getPlayers().size());
        assertFalse(updatedLobby.getPlayer(playerId2).isPresent());
        verify(lobbyRepository, times(1)).saveLobby(updatedLobby);
        verify(lobbyRepository, never()).deleteLobby(any());
    }

    @Test
    void leaveLobby_deletesLobbyWhenLastPlayerLeaves() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        Lobby result = lobbyService.leaveLobby(lobbyId, hostId);

        assertTrue(result.getPlayers().isEmpty());
        verify(lobbyRepository, times(1)).deleteLobby(lobbyId);
        verify(lobbyRepository, never()).saveLobby(any());
    }

    // --- Set Ready Tests ---

    @Test
    void setPlayerReady_success() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.saveLobby(any(Lobby.class))).thenAnswer(i -> i.getArgument(0));

        Lobby updatedLobby = lobbyService.setPlayerReady(lobbyId, hostId, true);

        assertTrue(updatedLobby.getPlayer(hostId).orElseThrow().isReady());
        verify(lobbyRepository, times(1)).saveLobby(updatedLobby);
    }

    // --- Start Game Tests ---

    @Test
    void startGame_success() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);
        lobby.setPlayerReady(hostId, true); // Host must be ready

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        // Use ArgumentCaptor to capture the Lobby object passed to saveLobby
        ArgumentCaptor<Lobby> lobbyCaptor = ArgumentCaptor.forClass(Lobby.class);
        when(lobbyRepository.saveLobby(lobbyCaptor.capture())).thenAnswer(i -> i.getArgument(0));

        Lobby startedLobby = lobbyService.startGame(lobbyId, hostId);

        assertEquals(LobbyState.IN_PROGRESS, startedLobby.getState());
        verify(lobbyRepository, times(1)).saveLobby(startedLobby);
        verify(lobbyEventPublisher, times(1)).publishStartGameRequest(startedLobby);
        assertEquals(LobbyState.IN_PROGRESS, lobbyCaptor.getValue().getState());
    }

    @Test
    void startGame_throwsExceptionWhenLobbyNotInWaitingState() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.IN_PROGRESS);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThrows(IllegalArgumentException.class, () -> lobbyService.startGame(lobbyId, hostId));
        verify(lobbyRepository, never()).saveLobby(any());
        verify(lobbyEventPublisher, never()).publishStartGameRequest(any());
    }

    @Test
    void startGame_throwsExceptionWhenNotHost() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThrows(IllegalArgumentException.class, () -> lobbyService.startGame(lobbyId, playerId2));
        verify(lobbyRepository, never()).saveLobby(any());
        verify(lobbyEventPublisher, never()).publishStartGameRequest(any());
    }
    

    // --- Finish Game Tests ---

    @Test
    void finishGame_success() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.IN_PROGRESS);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.saveLobby(any(Lobby.class))).thenAnswer(i -> i.getArgument(0));

        Lobby finishedLobby = lobbyService.finishGame(lobbyId, hostId);

        assertEquals(LobbyState.FINISHED, finishedLobby.getState());
        verify(lobbyRepository, times(1)).saveLobby(finishedLobby);
    }

    @Test
    void finishGame_throwsExceptionWhenLobbyNotInInProgressState() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThrows(IllegalArgumentException.class, () -> lobbyService.finishGame(lobbyId, hostId));
        verify(lobbyRepository, never()).saveLobby(any());
    }

    @Test
    void finishGame_throwsExceptionWhenNotHost() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.IN_PROGRESS);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThrows(IllegalArgumentException.class, () -> lobbyService.finishGame(lobbyId, playerId2));
        verify(lobbyRepository, never()).saveLobby(any());
    }

    // --- Get Available Lobbies Tests ---

    @Test
    void getAvailableLobbies_filtersByWaitingState() {
        Lobby waitingLobby1 = createTestLobby(new LobbyId(UUID.randomUUID()), gameId, hostId, hostPlayer, LobbyState.WAITING);
        Lobby inProgressLobby = createTestLobby(new LobbyId(UUID.randomUUID()), gameId, hostId, hostPlayer, LobbyState.IN_PROGRESS);

        // Mock the repository to return a mix of states (even though findByState(WAITING) should only return waiting)
        // This test verifies the service's final filter.
        List<Lobby> allLobbies = List.of(waitingLobby1, inProgressLobby);

        
        when(lobbyRepository.findByState(LobbyState.WAITING)).thenReturn(allLobbies); // Mocked for simplicity

        List<Lobby> availableLobbies = lobbyService.getAvailableLobbies(null); // Passing null should search by state

        assertEquals(1, availableLobbies.size());
        assertEquals(waitingLobby1.getId(), availableLobbies.get(0).getId());
        verify(lobbyRepository, times(1)).findByState(LobbyState.WAITING);
        verify(lobbyRepository, never()).findByGameId(any());
    }

    @Test
    void getAvailableLobbies_filtersByGameIdAndWaitingState() {
        GameId anotherGameId = new GameId(UUID.randomUUID());

        Lobby correctLobby = createTestLobby(new LobbyId(UUID.randomUUID()), gameId, hostId, hostPlayer, LobbyState.WAITING);
        Lobby wrongStateLobby = createTestLobby(new LobbyId(UUID.randomUUID()), gameId, hostId, hostPlayer, LobbyState.IN_PROGRESS);

        List<Lobby> gameLobbies = List.of(correctLobby, wrongStateLobby);

        
        when(lobbyRepository.findByGameId(gameId)).thenReturn(gameLobbies);

        List<Lobby> availableLobbies = lobbyService.getAvailableLobbies(gameId);

        assertEquals(1, availableLobbies.size());
        assertEquals(correctLobby.getId(), availableLobbies.get(0).getId());
        verify(lobbyRepository, times(1)).findByGameId(gameId);
        verify(lobbyRepository, never()).findByState(any());
    }

    // --- Close Lobby Tests ---

    @Test
    void closeLobby_success() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        lobbyService.closeLobby(lobbyId, hostId);

        verify(lobbyRepository, times(1)).deleteLobby(lobbyId);
    }

    @Test
    void closeLobby_throwsExceptionWhenNotHost() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.WAITING);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThrows(IllegalArgumentException.class, () -> lobbyService.closeLobby(lobbyId, playerId2));
        verify(lobbyRepository, never()).deleteLobby(any());
    }

    @Test
    void closeLobbyAfterGame_success() {
        Lobby lobby = createTestLobby(lobbyId, gameId, hostId, hostPlayer, LobbyState.IN_PROGRESS);

        
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.saveLobby(any(Lobby.class))).thenAnswer(i -> i.getArgument(0));

        lobbyService.closeLobbyAfterGame(lobbyId);

        ArgumentCaptor<Lobby> lobbyCaptor = ArgumentCaptor.forClass(Lobby.class);
        verify(lobbyRepository, times(1)).saveLobby(lobbyCaptor.capture());
        assertEquals(LobbyState.FINISHED, lobbyCaptor.getValue().getState());
        verify(lobbyRepository, times(1)).deleteLobby(lobbyId);
    }
}