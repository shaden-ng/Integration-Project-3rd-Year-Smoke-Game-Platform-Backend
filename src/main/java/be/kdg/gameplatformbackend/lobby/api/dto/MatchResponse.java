package be.kdg.gameplatformbackend.lobby.api.dto;

import be.kdg.gameplatformbackend.lobby.domain.GameStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record MatchResponse(
        UUID id,
        UUID lobbyId,
        GameStatus status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        long playTimeInSeconds
) {}
