package be.kdg.gameplatformbackend.achievement.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Entity
@Getter
@AllArgsConstructor
public class PlayerAchievementProgress {
    private final PlayerAchievementProgressId id;
    private final PlayerId playerId;
    private final AchievementId achievementId;
    private int currentProgress;
    private final int targetProgress;

    public void incrementProgress(int amount) {
        this.currentProgress += amount;
    }

    public boolean isCompleted() {
        return currentProgress >= targetProgress;
    }

    public double getProgressPercentage() {
        return (double) currentProgress / targetProgress * 100;
    }
}
