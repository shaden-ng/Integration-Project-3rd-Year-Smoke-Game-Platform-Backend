package be.kdg.gameplatformbackend.achievement.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.domain.player.*;
import be.kdg.gameplatformbackend.achievement.domain.*;
import be.kdg.gameplatformbackend.achievement.domain.criteria.CriteriaEvaluator;
import be.kdg.gameplatformbackend.achievement.domain.criteria.CriteriaEvaluatorFactory;
import be.kdg.gameplatformbackend.games.*;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameFinishedEvent;
import be.kdg.gameplatformbackend.games.infrastructure.messaging.events.GameMoveMadeEvent;
import be.kdg.gameplatformbackend.notification.application.NotificationService;
import be.kdg.gameplatformbackend.notification.domain.NotificationType;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AchievementService {
    private static final Logger logger = LoggerFactory.getLogger(AchievementService.class);
    private final AchievementRepository achievementRepository;
    private final PlayerAchievementRepository playerAchievementRepository;
    private final PlayerAchievementProgressRepository progressRepository;
    private final PlayerRepository playerRepository;
    private final NotificationService notificationService;
    private final CriteriaEvaluatorFactory evaluatorFactory;
    private final ObjectMapper objectMapper;

    public AchievementService(AchievementRepository achievementRepository,
                              PlayerAchievementRepository playerAchievementRepository,
                              PlayerAchievementProgressRepository progressRepository,
                              PlayerRepository playerRepository,
                              NotificationService notificationService,
                              CriteriaEvaluatorFactory evaluatorFactory) {
        this.achievementRepository = achievementRepository;
        this.playerAchievementRepository = playerAchievementRepository;
        this.progressRepository = progressRepository;
        this.playerRepository = playerRepository;
        this.notificationService = notificationService;
        this.evaluatorFactory = evaluatorFactory;
        this.objectMapper = new ObjectMapper();
    }

    public Achievement createAchievement(String name, GameId gameId, String description, String iconUrl, int pointsReward) {

        AchievementCriteria criteria = AchievementCriteria.winBased(1);
        Achievement achievement = new Achievement(
                new AchievementId(UUID.randomUUID()),
                gameId,
                name,
                description,
                iconUrl,
                pointsReward,
                criteria
        );
        return achievementRepository.addAchievement(achievement);
    }

    public Achievement createAchievementWithCriteria(String name, GameId gameId, String description, String iconUrl, int pointsReward, AchievementCriteria criteria) {
        Achievement achievement = new Achievement(
                new AchievementId(UUID.randomUUID()),
                gameId,
                name,
                description,
                iconUrl,
                pointsReward,
                criteria
        );
        return achievementRepository.addAchievement(achievement);
    }

    @Transactional(readOnly = true)
    public List<Achievement> getAllAchievements() {
        return achievementRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Achievement getAchievementById(AchievementId achievementId) {
        return achievementRepository.getAchievementById(achievementId)
                .orElseThrow(() -> new IllegalArgumentException("Achievement not found: " + achievementId));
    }

    public PlayerAchievement unlockAchievement(PlayerId playerId, AchievementId achievementId, LocalDateTime unlockedAt) {
        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        Achievement achievement = achievementRepository.getAchievementById(achievementId)
                .orElseThrow(() -> new IllegalArgumentException("Achievement not found: " + achievementId));

        if (playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievementId)) {
            throw new IllegalStateException("Player already has this achievement");
        }

        PlayerAchievement playerAchievement = new PlayerAchievement(
                new PlayerAchievementId(UUID.randomUUID()),
                playerId,
                achievementId,
                unlockedAt
        );

        player.addPoints(achievement.getPointsReward());
        playerRepository.savePlayer(player);

        notificationService.createNotification(
                playerId.id(),
                "Achievement Unlocked!",
                "You unlocked: " + achievement.getName() + " (+" + achievement.getPointsReward() + " points)",
                NotificationType.NEW_ACHIEVEMENT
        );

        return playerAchievementRepository.addPlayerAchievement(playerAchievement);
    }

    @Transactional(readOnly = true)
    public List<PlayerAchievement> getPlayerAchievements(PlayerId playerId) {
        playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));
        return playerAchievementRepository.findByPlayerId(playerId);
    }

    @Transactional(readOnly = true)
    public boolean hasPlayerUnlockedAchievement(PlayerId playerId, AchievementId achievementId) {
        return playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievementId);
    }

    public Achievement getAchievementFromGameByDescription(GameId gameId, String description) {
        return achievementRepository.findByGameIdAndDescription(gameId,description)
                .orElseThrow(() -> new NotFoundException("Achievement with description not found: "));
    }

    // MOVE EVENT EVALUATION

    public void evaluateMoveForAchievements(GameMoveMadeEvent event) {
        GameId gameId = new GameId(event.catalogGameId());
        PlayerId playerId = new PlayerId(event.playerId());

        logger.debug("Evaluating move event for player {} in game {}", playerId, gameId);

        List<Achievement> gameAchievements = achievementRepository.findAll().stream()
                .filter(ach -> ach.getGameId().equals(gameId))
                .toList();

        for (Achievement achievement : gameAchievements) {

            if (playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievement.getId())) {
                continue;
            }

            try {
                CriteriaEvaluator evaluator = evaluatorFactory.getEvaluator(achievement);

                if (achievement.getCriteria().isRequiresProgress()) {
                    handleProgressAchievement(achievement, playerId, event, evaluator);
                } else {
                    handleInstantAchievement(achievement, playerId, event, evaluator);
                }
            } catch (Exception e) {
                logger.error("Failed to evaluate achievement {} for move event: {}", achievement.getId(), e.getMessage(), e);
            }
        }
    }

    public void evaluateGameFinishForAchievements(GameFinishedEvent event) {
        GameId gameId = new GameId(event.catalogGameId());
        PlayerId winnerId = new PlayerId(event.winnerId());

        logger.debug("Evaluating game finish event for winner {} in game {}", winnerId, gameId);

        List<Achievement> gameAchievements = achievementRepository.findAll().stream()
                .filter(ach -> ach.getGameId().equals(gameId))
                .filter(ach -> ach.getCriteria().getCriteriaType() == CriteriaType.WIN_COUNT)
                .toList();

        for (Achievement achievement : gameAchievements) {
            if (playerAchievementRepository.existsByPlayerIdAndAchievementId(winnerId, achievement.getId())) {
                continue;
            }

            try {
                CriteriaEvaluator evaluator = evaluatorFactory.getEvaluator(achievement);

                PlayerAchievementProgress progress = progressRepository
                        .findByPlayerIdAndAchievementId(winnerId, achievement.getId())
                        .orElseGet(() -> {
                            int targetProgress = extractTargetProgress(achievement);
                            return new PlayerAchievementProgress(
                                    new PlayerAchievementProgressId(UUID.randomUUID()),
                                    winnerId,
                                    achievement.getId(),
                                    0,
                                    targetProgress
                            );
                        });

                int currentProgress = progress.getCurrentProgress();

                if (evaluator.evaluateGameFinished(achievement, event, currentProgress)) {
                    unlockAchievement(winnerId, achievement.getId(), LocalDateTime.now());
                    progressRepository.delete(progress);
                } else {
                    progress.incrementProgress(1);
                    progressRepository.save(progress);
                }
            } catch (Exception e) {
                logger.error("Failed to evaluate achievement {} for game finish event: {}", achievement.getId(), e.getMessage(), e);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<PlayerAchievementProgress> getPlayerProgress(PlayerId playerId) {
        return progressRepository.findByPlayerId(playerId);
    }

    // HELPER METHODS

    private void handleProgressAchievement(
            Achievement achievement,
            PlayerId playerId,
            GameMoveMadeEvent event,
            CriteriaEvaluator evaluator
    ) {
        PlayerAchievementProgress progress = progressRepository
                .findByPlayerIdAndAchievementId(playerId, achievement.getId())
                .orElseGet(() -> {
                    int targetProgress = extractTargetProgress(achievement);
                    return new PlayerAchievementProgress(
                            new PlayerAchievementProgressId(UUID.randomUUID()),
                            playerId,
                            achievement.getId(),
                            0,
                            targetProgress
                    );
                });

        int currentProgress = progress.getCurrentProgress();

        if (evaluator.evaluateMove(achievement, event, currentProgress)) {
            unlockAchievement(playerId, achievement.getId(),LocalDateTime.now());
            progressRepository.delete(progress);
        } else {

            int increment = evaluator.getProgressIncrement(achievement, event);
            if (increment > 0) {
                progress.incrementProgress(increment);
                progressRepository.save(progress);
            }
        }
    }

    private void handleInstantAchievement(
            Achievement achievement,
            PlayerId playerId,
            GameMoveMadeEvent event,
            CriteriaEvaluator evaluator
    ) {
        if (evaluator.evaluateMove(achievement, event, 0)) {
            unlockAchievement(playerId, achievement.getId(), LocalDateTime.now());
        }
    }

    private int extractTargetProgress(Achievement achievement) {
        try {
            JsonNode config = objectMapper.readTree(achievement.getCriteria().getCriteriaConfig());

            if (config.has("targetMoveCount")) {
                return config.get("targetMoveCount").asInt();
            } else if (config.has("targetWinCount")) {
                return config.get("targetWinCount").asInt();
            }

            return 100;
        } catch (Exception e) {
            logger.error("Failed to extract target progress from criteria config: {}", e.getMessage());
            return 100;
        }
    }
}