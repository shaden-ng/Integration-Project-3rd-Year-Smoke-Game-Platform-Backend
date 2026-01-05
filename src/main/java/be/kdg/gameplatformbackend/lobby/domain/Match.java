package be.kdg.gameplatformbackend.lobby.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@AggregateRoot
@Getter
public class Match {

    private final MatchId id;
    private final LobbyId lobbyId;
    private UUID gameInstanceId;
    private GameStatus status;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;

    public Match(MatchId id, LobbyId lobbyId) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.status = GameStatus.IN_PROGRESS;
        this.startTime = LocalDateTime.now();
    }

    public Match(MatchId id, LobbyId lobbyId, UUID gameInstanceId, GameStatus status, LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.gameInstanceId = gameInstanceId;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
    }



    public void finishMatch() {
        if (this.status != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        this.status = GameStatus.FINISHED;
        this.endTime = LocalDateTime.now();
    }

    public void cancelMatch() {
        if (this.status != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot cancel match. Current status: " + this.status + ". Only IN_PROGRESS matches can be cancelled.");
        }
        this.status = GameStatus.CANCELLED;
        this.endTime = LocalDateTime.now();
    }


    public long getPlayTime() {
        LocalDateTime end = (endTime != null) ? endTime : LocalDateTime.now();
        return Duration.between(startTime, end).toSeconds();
    }

}
