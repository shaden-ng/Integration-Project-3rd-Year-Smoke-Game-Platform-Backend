package be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievement.jpa;

import be.kdg.gameplatformbackend.achievement.domain.AchievementId;
import be.kdg.gameplatformbackend.achievement.domain.PlayerAchievement;
import be.kdg.gameplatformbackend.achievement.domain.PlayerAchievementId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "player_achievements")
@Getter
@AllArgsConstructor
public class JpaPlayerAchievementEntity {
    @Id
    private UUID id;
    private UUID playerId;
    private UUID achievementId;
    private LocalDateTime unlockedAt;

    protected JpaPlayerAchievementEntity() {}

    public static JpaPlayerAchievementEntity fromDomain(PlayerAchievement playerAchievement) {
        return new JpaPlayerAchievementEntity(
                playerAchievement.getId().id(),
                playerAchievement.getPlayerId().id(),
                playerAchievement.getAchievementId().id(),
                playerAchievement.getUnlockedAt()
        );
    }

    public PlayerAchievement toDomain() {
        return new PlayerAchievement(
                new PlayerAchievementId(id),
                new PlayerId(playerId),
                new AchievementId(achievementId),
                unlockedAt
        );
    }
}