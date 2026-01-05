package be.kdg.gameplatformbackend.achievement.infrastructure.messaging;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Component
public class AchievementRegistrationMapper {
    public String mapName(String externalName) {
        if (externalName == null || externalName.isBlank()) return externalName;

        if (externalName.contains("_")) {
            return Arrays.stream(externalName.split("_"))
                    .map(w -> w.substring(0, 1).toUpperCase() + w.substring(1).toLowerCase())
                    .collect(Collectors.joining(" "));
        } else {
            return externalName;
        }
    }
}
