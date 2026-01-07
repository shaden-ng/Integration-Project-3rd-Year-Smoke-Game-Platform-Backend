package be.kdg.gameplatformbackend.account.api.dtos;

import java.util.UUID;

public record PlayerInfo(
        UUID id,
        String userName,
        String profilePicture,
        int points
) {
}
