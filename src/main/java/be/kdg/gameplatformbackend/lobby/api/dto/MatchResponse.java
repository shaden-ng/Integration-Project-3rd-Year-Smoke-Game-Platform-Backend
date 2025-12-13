package be.kdg.gameplatformbackend.lobby.api.dto;

import be.kdg.gameplatformbackend.lobby.domain.GameStatus;
import be.kdg.gameplatformbackend.lobby.domain.Match;

import java.time.LocalDateTime;
import java.util.UUID;

public record MatchResponse(
        UUID id,
        UUID lobbyId,
        UUID gameInstanceId,
        GameStatus status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        long playTimeInSeconds
) {
    public static MatchResponse mapToResponse(Match match) {
        return new MatchResponse(
                match.getId().id(),
                match.getLobbyId().id(),
                match.getGameInstanceId(),
                match.getStatus(),
                match.getStartTime(),
                match.getEndTime(),
                match.getPlayTime()
        );
    }
}
