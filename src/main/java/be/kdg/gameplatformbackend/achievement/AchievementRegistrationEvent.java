package be.kdg.gameplatformbackend.achievement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AchievementRegistrationEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID gameId,
        String gameName,
        List<AchievementRegistrationDto> achievements
) {

}
