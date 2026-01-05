package be.kdg.gameplatformbackend.achievement.domain.criteria;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.achievement.domain.CriteriaType;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameFinishedEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameMoveMadeEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MoveCountEvaluator implements CriteriaEvaluator {
    private static final Logger logger = LoggerFactory.getLogger(MoveCountEvaluator.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean canEvaluate(Achievement achievement) {
        return achievement.getCriteria().getCriteriaType() == CriteriaType.MOVE_COUNT;
    }

    @Override
    public boolean evaluateMove(Achievement achievement, GameMoveMadeEvent event, int currentProgress) {
        try {
            JsonNode config = objectMapper.readTree(achievement.getCriteria().getCriteriaConfig());
            int targetMoveCount = config.get("targetMoveCount").asInt();
            return currentProgress + 1 >= targetMoveCount;
        } catch (Exception e) {
            logger.error("Failed to evaluate move count criteria: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean evaluateGameFinished(Achievement achievement, GameFinishedEvent event, int currentProgress) {
        return false;
    }

    @Override
    public int getProgressIncrement(Achievement achievement, GameMoveMadeEvent event) {
        return 1;
    }
}
