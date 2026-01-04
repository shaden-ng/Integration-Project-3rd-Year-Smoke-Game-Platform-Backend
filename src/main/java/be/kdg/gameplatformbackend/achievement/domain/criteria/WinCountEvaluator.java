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
public class WinCountEvaluator implements CriteriaEvaluator {
    private static final Logger logger = LoggerFactory.getLogger(WinCountEvaluator.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean canEvaluate(Achievement achievement) {
        return achievement.getCriteria().getCriteriaType() == CriteriaType.WIN_COUNT;
    }

    @Override
    public boolean evaluateMove(Achievement achievement, GameMoveMadeEvent event, int currentProgress) {
        return false;
    }

    @Override
    public boolean evaluateGameFinished(Achievement achievement, GameFinishedEvent event, int currentProgress) {
        try {
            JsonNode config = objectMapper.readTree(achievement.getCriteria().getCriteriaConfig());
            int targetWinCount = config.get("targetWinCount").asInt();

            return currentProgress + 1 >= targetWinCount;
        } catch (Exception e) {
            logger.error("Failed to evaluate win count criteria: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public int getProgressIncrement(Achievement achievement, GameMoveMadeEvent event) {
        return 0;
    }
}
