package be.kdg.gameplatformbackend.unit;

import be.kdg.gameplatformbackend.lobby.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MatchTest {

    private MatchId matchId;
    private LobbyId lobbyId;
    private UUID gameInstanceId;

    @BeforeEach
    void setUp() {
        matchId = new MatchId(UUID.randomUUID());
        lobbyId = new LobbyId(UUID.randomUUID());
        gameInstanceId = UUID.randomUUID();
    }

    @Test
    void newMatch_isCreatedWithInProgressStatusAndStartTime() {
        Match match = new Match(matchId, lobbyId);

        assertNotNull(match);
        assertEquals(GameStatus.IN_PROGRESS, match.getStatus());
        assertNotNull(match.getStartTime());
        assertNull(match.getEndTime());
    }

    @Test
    void finishMatch_changesStatusToFinishedAndSetsEndTime() {
        Match match = new Match(matchId, lobbyId);

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        match.finishMatch();

        assertEquals(GameStatus.FINISHED, match.getStatus());
        assertNotNull(match.getEndTime());
        assertTrue(match.getPlayTime() >= 0);
    }

    @Test
    void finishMatch_throwsExceptionWhenNotInProgress() {
        Match finishedMatch = new Match(matchId, lobbyId, gameInstanceId, GameStatus.FINISHED, LocalDateTime.now().minusHours(1), LocalDateTime.now());
        assertThrows(IllegalStateException.class, finishedMatch::finishMatch);

        Match cancelledMatch = new Match(matchId, lobbyId, gameInstanceId , GameStatus.CANCELLED, LocalDateTime.now().minusHours(1), LocalDateTime.now());
        assertThrows(IllegalStateException.class, cancelledMatch::finishMatch);
    }

    @Test
    void cancelMatch_changesStatusToCancelledAndSetsEndTime() {
        Match match = new Match(matchId, lobbyId);

        match.cancelMatch();

        assertEquals(GameStatus.CANCELLED, match.getStatus());
        assertNotNull(match.getEndTime());
    }

    @Test
    void cancelMatch_throwsExceptionWhenNotInProgress() {
        // FINISHED match
        Match finishedMatch = new Match(matchId, lobbyId, gameInstanceId, GameStatus.FINISHED, LocalDateTime.now().minusHours(1), LocalDateTime.now());
        assertThrows(IllegalStateException.class, finishedMatch::cancelMatch);

        // CANCELLED match (trying to cancel again)
        Match cancelledMatch = new Match(matchId, lobbyId, gameInstanceId,GameStatus.CANCELLED, LocalDateTime.now().minusHours(1), LocalDateTime.now());
        assertThrows(IllegalStateException.class, cancelledMatch::cancelMatch);
    }

    @Test
    void getPlayTime_calculatesCorrectDurationForFinishedMatch() {
        LocalDateTime start = LocalDateTime.now().minusMinutes(5).minusSeconds(30);
        LocalDateTime end = LocalDateTime.now();
        long expectedDurationSeconds = java.time.Duration.between(start, end).toSeconds();

        Match finishedMatch = new Match(matchId, lobbyId, gameInstanceId,GameStatus.FINISHED, start, end);

        long actualDurationSeconds = finishedMatch.getPlayTime();
        assertTrue(actualDurationSeconds >= expectedDurationSeconds - 1 && actualDurationSeconds <= expectedDurationSeconds + 1);
    }

    @Test
    void getPlayTime_calculatesDurationFromStartTimeToNowForInProgressMatch() {
        LocalDateTime start = LocalDateTime.now().minusSeconds(5);
        Match inProgressMatch = new Match(matchId, lobbyId, gameInstanceId,GameStatus.IN_PROGRESS, start, null);

        long actualPlayTime = inProgressMatch.getPlayTime();
        assertTrue(actualPlayTime >= 4 && actualPlayTime <= 6);
    }
}