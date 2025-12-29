package be.kdg.gameplatformbackend.achievement.domain;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;

@Entity
@Getter
@AllArgsConstructor
public class PlayerAchievement {
    private final PlayerAchievementId id;
    private final PlayerId playerId;
    private final AchievementId achievementId;
    private final LocalDateTime unlockedAt;
}