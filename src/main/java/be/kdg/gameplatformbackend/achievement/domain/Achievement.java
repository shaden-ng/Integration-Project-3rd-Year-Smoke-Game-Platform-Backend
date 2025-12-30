package be.kdg.gameplatformbackend.achievement.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

@AggregateRoot
@Getter
@AllArgsConstructor
public class Achievement {
    private final AchievementId id;
    private final String name;
    private final String description;
    private final String iconUrl;
    private final int pointsReward;
}