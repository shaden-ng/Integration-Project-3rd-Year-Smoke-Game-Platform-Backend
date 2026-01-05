package be.kdg.gameplatformbackend.achievement.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
@Getter
@AllArgsConstructor
public class AchievementCriteria {
    private final CriteriaType criteriaType;
    private final String criteriaConfig;
    private final boolean requiresProgress;

    public static AchievementCriteria moveBased(int targetMoveCount) {
        String config = String.format("{\"targetMoveCount\": %d}", targetMoveCount);
        return new AchievementCriteria(CriteriaType.MOVE_COUNT, config, true);
    }

    public static AchievementCriteria firstMove() {
        String config = "{\"moveNumber\": 1}";
        return new AchievementCriteria(CriteriaType.SPECIFIC_MOVE, config, false);
    }

    public static AchievementCriteria winBased(int targetWinCount) {
        String config = String.format("{\"targetWinCount\": %d}", targetWinCount);
        return new AchievementCriteria(CriteriaType.WIN_COUNT, config, true);
    }

    public static AchievementCriteria timeBased(long maxDurationSeconds) {
        String config = String.format("{\"maxDurationSeconds\": %d}", maxDurationSeconds);
        return new AchievementCriteria(CriteriaType.TIME_BASED, config, false);
    }

    public static AchievementCriteria customPattern(String jsonPattern) {
        return new AchievementCriteria(CriteriaType.CUSTOM_PATTERN, jsonPattern, false);
    }
}
