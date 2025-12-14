package be.kdg.gameplatformbackend.unit;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.application.*;
import be.kdg.gameplatformbackend.lobby.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceUnitTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private LobbyRepository lobbyRepository;

    @InjectMocks
    private MatchService matchService;

    private LobbyId lobbyId;
    private MatchId matchId;
    private PlayerId hostId;
    private PlayerId nonHostId;
    private Lobby inProgressLobby;
    private Match inProgressMatch;
    private UUID gameInstanceId;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        matchId = new MatchId(UUID.randomUUID());
        hostId = new PlayerId(UUID.randomUUID());
        nonHostId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        gameInstanceId = UUID.randomUUID();


        inProgressLobby = new Lobby(lobbyId, gameId, LobbyState.IN_PROGRESS, hostId,
                List.of(new LobbyPlayer(hostId, "HostName", "pic.url", true)), LocalDateTime.now());

        inProgressMatch = new Match(matchId, lobbyId, gameInstanceId, GameStatus.IN_PROGRESS, LocalDateTime.now().minusMinutes(5), null);
    }

    // --- Create Match Tests ---

    @Test
    void testCreateMatchSuccess() {
        // Arrange
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));
        when(matchRepository.saveMatch(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Match createdMatch = matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now());

        // Assert
        assertNotNull(createdMatch);
        assertEquals(lobbyId, createdMatch.getLobbyId());
        assertEquals(gameInstanceId, createdMatch.getGameInstanceId());
        assertEquals(GameStatus.IN_PROGRESS, createdMatch.getStatus());
        verify(matchRepository, times(1)).saveMatch(any(Match.class));
    }

    @Test
    void testCreateMatchLobbyNotFound() {
        // Arrange
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now());
        });
        assertTrue(thrown.getMessage().contains("Lobby not found"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchNotHost() {
        // Arrange
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(lobbyId, nonHostId, gameInstanceId, LocalDateTime.now());
        });
        assertTrue(thrown.getMessage().contains("Only lobby host can create a match"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchLobbyStateWaiting() {
        // Arrange
        Lobby waitingLobby = new Lobby(lobbyId, new GameId(UUID.randomUUID()), LobbyState.WAITING, hostId, Collections.emptyList(), LocalDateTime.now());
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(waitingLobby));

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now());
        });
        assertTrue(thrown.getMessage().contains("Lobby must be in progress to create a match"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchNullGameInstanceId() {
        // Arrange
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(lobbyId, hostId, null, LocalDateTime.now());
        });
        assertTrue(thrown.getMessage().contains("Game instance ID is required"));
        verify(matchRepository, never()).saveMatch(any());
    }

    // --- Finish Match Tests ---

    @Test
    void testFinishMatchSuccess() {
        // Arrange
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(inProgressMatch));
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        when(matchRepository.saveMatch(matchCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Match finishedMatch = matchService.finishMatch(matchId);

        // Assert
        assertEquals(GameStatus.FINISHED, finishedMatch.getStatus());
        assertNotNull(finishedMatch.getEndTime());
        verify(matchRepository, times(1)).saveMatch(matchCaptor.getValue());
    }

    @Test
    void testFinishMatchNotFound() {
        // Arrange
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            matchService.finishMatch(matchId);
        });
        assertTrue(thrown.getMessage().contains("Match not found"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testFinishMatchAlreadyFinished() {
        // Arrange
        Match finishedMatch = new Match(matchId, lobbyId, gameInstanceId, GameStatus.FINISHED, LocalDateTime.now().minusMinutes(10), LocalDateTime.now());
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(finishedMatch));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            matchService.finishMatch(matchId);
        });
        verify(matchRepository, never()).saveMatch(any());
    }

    // --- Cancel Match Tests ---

    @Test
    void testCancelMatchSuccess() {
        // Arrange
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(inProgressMatch));
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        when(matchRepository.saveMatch(matchCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Match cancelledMatch = matchService.cancelMatch(matchId);

        // Assert
        assertEquals(GameStatus.CANCELLED, cancelledMatch.getStatus());
        assertNotNull(cancelledMatch.getEndTime());
        verify(matchRepository, times(1)).saveMatch(matchCaptor.getValue());
    }

    @Test
    void testCancelMatchNotFound() {
        // Arrange
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            matchService.cancelMatch(matchId);
        });
        assertTrue(thrown.getMessage().contains("Match not found"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCancelMatchAlreadyFinished() {
        // Arrange
        Match finishedMatch = new Match(matchId, lobbyId, gameInstanceId, GameStatus.FINISHED, LocalDateTime.now().minusMinutes(10), LocalDateTime.now());
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(finishedMatch));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            matchService.cancelMatch(matchId);
        });
        verify(matchRepository, never()).saveMatch(any());
    }
}