package be.kdg.gameplatformbackend.lobby.api.dto;

import java.util.UUID;

public record LobbyPlayerResponse(
        UUID playerId,
        String userName,
        String profilePicture,
        boolean isReady
) {}
