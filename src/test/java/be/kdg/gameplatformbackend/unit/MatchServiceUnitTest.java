package be.kdg.gameplatformbackend.unit;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.lobby.application.MatchService;
import be.kdg.gameplatformbackend.lobby.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private GameApi gameApi;

    @InjectMocks
    private MatchService matchService;

    private LobbyId lobbyId;
    private MatchId matchId;
    private PlayerId hostId;
    private PlayerId nonHostId;
    private GameId gameId;
    private Lobby inProgressLobby;
    private Match inProgressMatch;
    private UUID gameInstanceId;
    private Player hostPlayer;
    private GameDto gameDto;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        matchId = new MatchId(UUID.randomUUID());
        hostId = new PlayerId(UUID.randomUUID());
        nonHostId = new PlayerId(UUID.randomUUID());
        gameId = new GameId(UUID.randomUUID());
        gameInstanceId = UUID.randomUUID();

        // Create host player
        hostPlayer = new Player(
                hostId,
                "HostName",
                "host@test.com",
                "password",
                "pic.url",
                null,
                0
        );

        // Create in-progress lobby
        inProgressLobby = new Lobby(
                lobbyId,
                gameId,
                LobbyState.IN_PROGRESS,
                hostId,
                List.of(new LobbyPlayer(hostId, "HostName", "pic.url", PlayerType.HUMAN, true)),
                LocalDateTime.now()
        );

        // Create in-progress match
        inProgressMatch = new Match(
                matchId,
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now().minusMinutes(5),
                null
        );

        // Create game DTO
        gameDto = new GameDto(
                gameId.id(),
                "Test Game",
                "Test Description",
                "http://test-game.com",
                BigDecimal.valueOf(9.99),
                2,
                4,
                "banner.png",
                "display.png",
                new String[]{},
                new String[]{},
                new String[]{},
                "Test Developer",
                LocalDateTime.now(),
                false
        );
    }

    // --- Create Match Tests ---

    @Test
    void testCreateMatchSuccess() {
        // Arrange
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(false);
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.of(hostPlayer));
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));
        doNothing().when(matchRepository).saveMatch(any(Match.class));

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
    void testCreateMatchReturnsExistingWhenAlreadyExists() {
        // Arrange
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(true);
        when(matchRepository.findByLobbyId(lobbyId)).thenReturn(Optional.of(inProgressMatch));

        // Act
        Match result = matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now());

        // Assert
        assertNotNull(result);
        assertEquals(inProgressMatch.getId(), result.getId());
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchPlayerNotFound() {
        // Arrange
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(false);
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now())
        );
        assertTrue(thrown.getMessage().contains("Host player not found"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchLobbyNotFound() {
        // Arrange
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(false);
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.of(hostPlayer));
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now())
        );
        assertTrue(thrown.getMessage().contains("Lobby not found"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchNotHost() {
        // Arrange
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(false);
        when(playerRepository.getPlayerById(nonHostId)).thenReturn(Optional.of(hostPlayer));
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> matchService.createMatch(lobbyId, nonHostId, gameInstanceId, LocalDateTime.now())
        );
        assertTrue(thrown.getMessage().contains("Only lobby host can create a match"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchLobbyStateWaiting() {
        // Arrange
        Lobby waitingLobby = new Lobby(
                lobbyId,
                gameId,
                LobbyState.WAITING,
                hostId,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(false);
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.of(hostPlayer));
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(waitingLobby));

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now())
        );
        assertTrue(thrown.getMessage().contains("Lobby must be in progress to create a match"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCreateMatchNullGameInstanceId() {
        // Arrange
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(false);
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.of(hostPlayer));
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));

        // Act & Assert
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> matchService.createMatch(lobbyId, hostId, null, LocalDateTime.now())
        );
        assertTrue(thrown.getMessage().contains("Game instance ID is required"));
        verify(matchRepository, never()).saveMatch(any());
    }

    // --- Get Match Tests ---

    @Test
    void testGetMatchById() {
        // Arrange
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(inProgressMatch));

        // Act
        Optional<Match> result = matchService.getMatchById(matchId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(matchId, result.get().getId());
        verify(matchRepository).getMatchById(matchId);
    }

    @Test
    void testGetMatchByLobbyId() {
        // Arrange
        when(matchRepository.findByLobbyId(lobbyId)).thenReturn(Optional.of(inProgressMatch));

        // Act
        Optional<Match> result = matchService.getMatchByLobbyId(lobbyId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(lobbyId, result.get().getLobbyId());
        verify(matchRepository).findByLobbyId(lobbyId);
    }

    @Test
    void testGetMatchByGameInstanceId() {
        // Arrange
        when(matchRepository.findByGameInstanceId(gameInstanceId)).thenReturn(Optional.of(inProgressMatch));

        // Act
        Optional<Match> result = matchService.getMatchByGameInstanceId(gameInstanceId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(gameInstanceId, result.get().getGameInstanceId());
        verify(matchRepository).findByGameInstanceId(gameInstanceId);
    }

    // --- Finish Match Tests ---

    @Test
    void testFinishMatchSuccess() {
        // Arrange
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(inProgressMatch));
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        doNothing().when(matchRepository).saveMatch(matchCaptor.capture());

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
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> matchService.finishMatch(matchId)
        );
        assertTrue(thrown.getMessage().contains("Match not found"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testFinishMatchAlreadyFinished() {
        // Arrange
        Match finishedMatch = new Match(
                matchId,
                lobbyId,
                gameInstanceId,
                GameStatus.FINISHED,
                LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now()
        );
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(finishedMatch));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> matchService.finishMatch(matchId));
        verify(matchRepository, never()).saveMatch(any());
    }

    // --- Cancel Match Tests ---

    @Test
    void testCancelMatchSuccess() {
        // Arrange
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(inProgressMatch));
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        doNothing().when(matchRepository).saveMatch(matchCaptor.capture());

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
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> matchService.cancelMatch(matchId)
        );
        assertTrue(thrown.getMessage().contains("Match not found"));
        verify(matchRepository, never()).saveMatch(any());
    }

    @Test
    void testCancelMatchAlreadyFinished() {
        // Arrange
        Match finishedMatch = new Match(
                matchId,
                lobbyId,
                gameInstanceId,
                GameStatus.FINISHED,
                LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now()
        );
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(finishedMatch));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> matchService.cancelMatch(matchId));
        verify(matchRepository, never()).saveMatch(any());
    }

    // --- ToMatchResponse Tests ---

    @Test
    void testToMatchResponse() {
        // Arrange
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));
        when(gameApi.getGameInfo(gameId)).thenReturn(gameDto);

        // Act
        var response = matchService.toMatchResponse(inProgressMatch);

        // Assert
        assertNotNull(response);
        assertEquals(matchId.id(), response.id());
        assertEquals(lobbyId.id(), response.lobbyId());
        assertEquals(gameInstanceId, response.gameInstanceId());
        verify(lobbyRepository).getLobbyById(lobbyId);
        verify(gameApi).getGameInfo(gameId);
    }

    @Test
    void testToMatchResponseLobbyNotFound() {
        // Arrange
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> matchService.toMatchResponse(inProgressMatch));
        verify(lobbyRepository).getLobbyById(lobbyId);
        verify(gameApi, never()).getGameInfo(any());
    }
}