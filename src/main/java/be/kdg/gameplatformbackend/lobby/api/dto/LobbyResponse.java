package be.kdg.gameplatformbackend.lobby.api.dto;

import be.kdg.gameplatformbackend.lobby.domain.LobbyState;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record LobbyResponse(
        UUID id,
        UUID gameId,
        LobbyState state,
        UUID host,
        List<LobbyPlayerResponse> players,
        LocalDateTime createdAt
) {}
