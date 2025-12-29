package be.kdg.gameplatformbackend.achievement.infrastructure.achievement.jpa;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.achievement.domain.AchievementId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "achievements")
@Getter
@AllArgsConstructor
public class JpaAchievementEntity {
    @Id
    private UUID id;
    private String name;
    private String description;
    private String iconUrl;
    private int pointsReward;

    protected JpaAchievementEntity() {}

    public static JpaAchievementEntity fromDomain(Achievement achievement) {
        return new JpaAchievementEntity(
                achievement.getId().id(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getIconUrl(),
                achievement.getPointsReward()
        );
    }

    public Achievement toDomain() {
        return new Achievement(
                new AchievementId(id),
                name,
                description,
                iconUrl,
                pointsReward
        );
    }
}