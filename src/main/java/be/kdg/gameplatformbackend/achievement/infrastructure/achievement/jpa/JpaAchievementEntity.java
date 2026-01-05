package be.kdg.gameplatformbackend.achievement.infrastructure.achievement.jpa;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.achievement.domain.AchievementCriteria;
import be.kdg.gameplatformbackend.achievement.domain.AchievementId;
import be.kdg.gameplatformbackend.achievement.domain.CriteriaType;
import be.kdg.gameplatformbackend.games.*;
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
    private UUID gameId;
    private String name;
    private String description;
    private String iconUrl;
    private int pointsReward;

    @Enumerated(EnumType.STRING)
    private CriteriaType criteriaType;

    @Column(columnDefinition = "TEXT")
    private String criteriaConfig;

    private boolean requiresProgress;

    protected JpaAchievementEntity() {}

    public static JpaAchievementEntity fromDomain(Achievement achievement) {
        return new JpaAchievementEntity(
                achievement.getId().id(),
                achievement.getGameId().id(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getIconUrl(),
                achievement.getPointsReward(),
                achievement.getCriteria().getCriteriaType(),
                achievement.getCriteria().getCriteriaConfig(),
                achievement.getCriteria().isRequiresProgress()
        );
    }

    public Achievement toDomain() {
        AchievementCriteria criteria = new AchievementCriteria(
                criteriaType,
                criteriaConfig,
                requiresProgress
        );
        return new Achievement(
                new AchievementId(id),
                new GameId(gameId),
                name,
                description,
                iconUrl,
                pointsReward,
                criteria
        );
    }
}