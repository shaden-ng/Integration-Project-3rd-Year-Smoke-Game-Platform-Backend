package be.kdg.gameplatformbackend.lobby.api.dto;

import be.kdg.gameplatformbackend.lobby.domain.GameStatus;
import be.kdg.gameplatformbackend.lobby.domain.Match;

import java.time.LocalDateTime;
import java.util.UUID;

public record MatchResponse(
        UUID id,
        UUID lobbyId,
        UUID gameInstanceId,
        String gameUrl,
        GameStatus status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        long playTimeInSeconds
) {
    public static MatchResponse mapToResponse(Match match, String gameBaseUrl, boolean isDirectUrl) {
        // Compute gameUrl based on game type
        String gameUrl = isDirectUrl
            ? gameBaseUrl  // Direct URL: use the full URL as-is
            : gameBaseUrl + "/game/" + match.getGameInstanceId();  // RabbitMQ game: construct URL

        return new MatchResponse(
                match.getId().id(),
                match.getLobbyId().id(),
                match.getGameInstanceId(),
                gameUrl,
                match.getStatus(),
                match.getStartTime(),
                match.getEndTime(),
                match.getPlayTime()
        );
    }
}
