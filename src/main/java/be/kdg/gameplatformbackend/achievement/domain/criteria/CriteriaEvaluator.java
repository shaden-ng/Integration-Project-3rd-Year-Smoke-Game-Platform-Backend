package be.kdg.gameplatformbackend.achievement.domain.criteria;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameFinishedEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameMoveMadeEvent;

public interface CriteriaEvaluator {
    boolean canEvaluate(Achievement achievement);
    boolean evaluateMove(Achievement achievement, GameMoveMadeEvent event, int currentProgress);
    boolean evaluateGameFinished(Achievement achievement, GameFinishedEvent event, int currentProgress);
    int getProgressIncrement(Achievement achievement, GameMoveMadeEvent event);
}
