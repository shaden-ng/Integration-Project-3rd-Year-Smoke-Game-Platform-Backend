package be.kdg.gameplatformbackend.lobby.api.dto;

import be.kdg.gameplatformbackend.lobby.domain.Lobby;
import be.kdg.gameplatformbackend.lobby.domain.LobbyState;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record LobbyResponse(
        UUID id,
        UUID gameId,
        LobbyState state,
        UUID host,
        List<LobbyPlayerResponse> players,
        LocalDateTime createdAt
) {
    public static LobbyResponse mapToResponse(Lobby lobby) {
        List<LobbyPlayerResponse> playerResponses = lobby.getPlayers().stream()
                .map(player -> new LobbyPlayerResponse(
                        player.getPlayerId().id(),
                        player.getUserName(),
                        player.getProfilePicture(),
                        player.getPlayerType().name(),
                        player.isReady()
                ))
                .collect(Collectors.toList());

        return new LobbyResponse(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getState(),
                lobby.getHost().id(),
                playerResponses,
                lobby.getCreatedAt()
        );
    }
}
