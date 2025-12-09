package be.kdg.gameplatformbackend.lobby.infrastructure.player;

import java.util.UUID;

public record PlayerResponse(
        UUID id,
        String userName,
        String email,
        String profilePicture
) {
}
