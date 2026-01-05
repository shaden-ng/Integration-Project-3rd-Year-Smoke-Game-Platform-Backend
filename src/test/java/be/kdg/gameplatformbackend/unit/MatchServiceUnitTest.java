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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
    private PlayerId hostId;
    private PlayerId nonHostId;
    private UUID gameInstanceId;
    private Lobby inProgressLobby;
    private GameId gameId;
    private Player hostPlayer;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        hostId = new PlayerId(UUID.randomUUID());
        nonHostId = new PlayerId(UUID.randomUUID());
        gameInstanceId = UUID.randomUUID();
        gameId = new GameId(UUID.randomUUID());

        // Create a mock Player
        hostPlayer = mock(Player.class);
        when(hostPlayer.getId()).thenReturn(hostId);

        // Create lobby in IN_PROGRESS state with host
        inProgressLobby = new Lobby(
                lobbyId,
                gameId,
                LobbyState.IN_PROGRESS,
                hostId,
                Collections.singletonList(
                        new LobbyPlayer(hostId, "HostPlayer", "host.png", PlayerType.HUMAN, true)
                ),
                LocalDateTime.now()
        );

        // Mock GameDto for toMatchResponse
        GameDto mockGameDto = new GameDto(
                gameId.id(),
                "Test Game",
                "Test Description",
                "http://localhost:8080/test-game",
                new BigDecimal("29.99"),
                2,
                4,
                "banner.png",
                "display.png",
                new String[]{"screenshot1.png"},
                new String[]{"Windows 10"},
                new String[]{"Multiplayer"},
                "Test Developer",
                LocalDateTime.now(),
                false
        );
        when(gameApi.getGameInfo(any(GameId.class))).thenReturn(mockGameDto);
    }

    @Test
    void testCreateMatchSuccess() {
        // Arrange
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(false);
        when(playerRepository.getPlayerById(hostId)).thenReturn(Optional.of(hostPlayer));
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));

        // Act
        Match result = matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now());

        // Assert
        assertNotNull(result);
        assertEquals(lobbyId, result.getLobbyId());
        assertEquals(gameInstanceId, result.getGameInstanceId());
        assertEquals(GameStatus.IN_PROGRESS, result.getStatus());
        verify(matchRepository, times(1)).saveMatch(any(Match.class));
    }

    @Test
    void testCreateMatchAlreadyExists() {
        // Arrange
        Match existingMatch = new Match(
                new MatchId(UUID.randomUUID()),
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now(),
                null
        );
        when(matchRepository.existsByLobbyId(lobbyId)).thenReturn(true);
        when(matchRepository.findByLobbyId(lobbyId)).thenReturn(Optional.of(existingMatch));

        // Act
        Match result = matchService.createMatch(lobbyId, hostId, gameInstanceId, LocalDateTime.now());

        // Assert
        assertNotNull(result);
        assertEquals(existingMatch.getId(), result.getId());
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

        // Create a non-host player
        Player nonHostPlayer = mock(Player.class);
        when(nonHostPlayer.getId()).thenReturn(nonHostId);
        when(playerRepository.getPlayerById(nonHostId)).thenReturn(Optional.of(nonHostPlayer));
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
                Collections.singletonList(
                        new LobbyPlayer(hostId, "HostPlayer", "host.png", PlayerType.HUMAN, true)
                ),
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

    @Test
    void testFinishMatchSuccess() {
        // Arrange
        MatchId matchId = new MatchId(UUID.randomUUID());
        Match match = new Match(
                matchId,
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now(),
                null
        );
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(match));

        // Act
        Match result = matchService.finishMatch(matchId);

        // Assert
        assertNotNull(result);
        assertEquals(GameStatus.FINISHED, result.getStatus());
        assertNotNull(result.getEndTime());
        verify(matchRepository, times(1)).saveMatch(match);
    }

    @Test
    void testFinishMatchNotFound() {
        // Arrange
        MatchId matchId = new MatchId(UUID.randomUUID());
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
    void testCancelMatchSuccess() {
        // Arrange
        MatchId matchId = new MatchId(UUID.randomUUID());
        Match match = new Match(
                matchId,
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now(),
                null
        );
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(match));

        // Act
        Match result = matchService.cancelMatch(matchId);

        // Assert
        assertNotNull(result);
        assertEquals(GameStatus.CANCELLED, result.getStatus());
        assertNotNull(result.getEndTime());
        verify(matchRepository, times(1)).saveMatch(match);
    }

    @Test
    void testCancelMatchNotFound() {
        // Arrange
        MatchId matchId = new MatchId(UUID.randomUUID());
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
    void testGetMatchById() {
        // Arrange
        MatchId matchId = new MatchId(UUID.randomUUID());
        Match match = new Match(
                matchId,
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now(),
                null
        );
        when(matchRepository.getMatchById(matchId)).thenReturn(Optional.of(match));

        // Act
        Optional<Match> result = matchService.getMatchById(matchId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(matchId, result.get().getId());
    }

    @Test
    void testGetMatchByLobbyId() {
        // Arrange
        Match match = new Match(
                new MatchId(UUID.randomUUID()),
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now(),
                null
        );
        when(matchRepository.findByLobbyId(lobbyId)).thenReturn(Optional.of(match));

        // Act
        Optional<Match> result = matchService.getMatchByLobbyId(lobbyId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(lobbyId, result.get().getLobbyId());
    }

    @Test
    void testGetMatchByGameInstanceId() {
        // Arrange
        Match match = new Match(
                new MatchId(UUID.randomUUID()),
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now(),
                null
        );
        when(matchRepository.findByGameInstanceId(gameInstanceId)).thenReturn(Optional.of(match));

        // Act
        Optional<Match> result = matchService.getMatchByGameInstanceId(gameInstanceId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(gameInstanceId, result.get().getGameInstanceId());
    }

    @Test
    void testToMatchResponse() {
        // Arrange
        Match match = new Match(
                new MatchId(UUID.randomUUID()),
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                LocalDateTime.now(),
                null
        );
        when(lobbyRepository.getLobbyById(lobbyId)).thenReturn(Optional.of(inProgressLobby));

        // Act
        var response = matchService.toMatchResponse(match);

        // Assert
        assertNotNull(response);
        assertEquals(match.getId().id(), response.id());
        assertEquals(match.getLobbyId().id(), response.lobbyId());
        assertEquals(match.getGameInstanceId(), response.gameInstanceId());
        assertEquals("http://localhost:8080/test-game/game/" + gameInstanceId, response.gameUrl());
    }
}