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
public class TimeBasedEvaluator implements CriteriaEvaluator {
    private static final Logger logger = LoggerFactory.getLogger(TimeBasedEvaluator.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean canEvaluate(Achievement achievement) {
        return achievement.getCriteria().getCriteriaType() == CriteriaType.TIME_BASED;
    }

    @Override
    public boolean evaluateMove(Achievement achievement, GameMoveMadeEvent event, int currentProgress) {
        return false;
    }

    @Override
    public boolean evaluateGameFinished(Achievement achievement, GameFinishedEvent event, int currentProgress) {
        return false;
    }

    public boolean evaluateGameDuration(Achievement achievement, long durationSeconds) {
        try {
            JsonNode config = objectMapper.readTree(achievement.getCriteria().getCriteriaConfig());
            long maxDurationSeconds = config.get("maxDurationSeconds").asLong();

            return durationSeconds <= maxDurationSeconds;
        } catch (Exception e) {
            logger.error("Failed to evaluate time-based criteria: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public int getProgressIncrement(Achievement achievement, GameMoveMadeEvent event) {
        return 0;
    }
}
