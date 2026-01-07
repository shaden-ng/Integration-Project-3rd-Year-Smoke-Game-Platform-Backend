package be.kdg.gameplatformbackend.achievement.domain.criteria;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CriteriaEvaluatorFactory {
    private final List<CriteriaEvaluator> evaluators;

    public CriteriaEvaluatorFactory(List<CriteriaEvaluator> evaluators) {
        this.evaluators = evaluators;
    }

    public CriteriaEvaluator getEvaluator(Achievement achievement) {
        return evaluators.stream()
                .filter(evaluator -> evaluator.canEvaluate(achievement))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No evaluator found for criteria type: " + achievement.getCriteria().getCriteriaType()
                ));
    }
}
