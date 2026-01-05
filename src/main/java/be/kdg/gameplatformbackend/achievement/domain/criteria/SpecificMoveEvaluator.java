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
public class SpecificMoveEvaluator implements CriteriaEvaluator {
    private static final Logger logger = LoggerFactory.getLogger(SpecificMoveEvaluator.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean canEvaluate(Achievement achievement) {
        return achievement.getCriteria().getCriteriaType() == CriteriaType.SPECIFIC_MOVE;
    }

    @Override
    public boolean evaluateMove(Achievement achievement, GameMoveMadeEvent event, int currentProgress) {
        try {
            JsonNode config = objectMapper.readTree(achievement.getCriteria().getCriteriaConfig());

            if (config.has("moveNumber")) {
                int targetMoveNumber = config.get("moveNumber").asInt();
                return event.moveNumber() == targetMoveNumber;
            }

            return false;
        } catch (Exception e) {
            logger.error("Failed to evaluate specific move criteria: {}", e.getMessage());
            return false;
        }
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
