package be.kdg.gameplatformbackend.achievement.domain.criteria;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.achievement.domain.CriteriaType;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameFinishedEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameMoveMadeEvent;
import org.springframework.stereotype.Component;

@Component
public class CustomPatternEvaluator implements CriteriaEvaluator {

    @Override
    public boolean canEvaluate(Achievement achievement) {
        return achievement.getCriteria().getCriteriaType() == CriteriaType.CUSTOM_PATTERN;
    }

    @Override
    public boolean evaluateMove(Achievement achievement, GameMoveMadeEvent event, int currentProgress) {
        return false;
    }

    @Override
    public boolean evaluateGameFinished(Achievement achievement, GameFinishedEvent event, int currentProgress) {
        return false;
    }

    @Override
    public int getProgressIncrement(Achievement achievement, GameMoveMadeEvent event) {

        return 0;
    }

}