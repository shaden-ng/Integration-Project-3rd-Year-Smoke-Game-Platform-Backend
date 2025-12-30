package be.kdg.gameplatformbackend.achievement.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record AchievementId(UUID id) {
    public AchievementId {
        Assert.notNull(id, "value must not be null");
    }
}
