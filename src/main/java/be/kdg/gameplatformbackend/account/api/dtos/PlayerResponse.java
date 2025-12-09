package be.kdg.gameplatformbackend.account.api.dtos;

import java.util.UUID;

public record PlayerResponse(
        UUID id,
        String userName,
        String email,
        String profilePicture
) {
}
