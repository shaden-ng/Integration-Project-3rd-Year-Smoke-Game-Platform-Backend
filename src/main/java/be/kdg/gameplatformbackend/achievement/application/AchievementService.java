package be.kdg.gameplatformbackend.achievement.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.domain.player.*;
import be.kdg.gameplatformbackend.achievement.domain.*;
import be.kdg.gameplatformbackend.games.*;
import be.kdg.gameplatformbackend.notification.application.NotificationService;
import be.kdg.gameplatformbackend.notification.domain.NotificationType;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AchievementService {
    private final AchievementRepository achievementRepository;
    private final PlayerAchievementRepository playerAchievementRepository;
    private final PlayerRepository playerRepository;
    private final NotificationService notificationService;

    public AchievementService(AchievementRepository achievementRepository,
                              PlayerAchievementRepository playerAchievementRepository,
                              PlayerRepository playerRepository,
                              NotificationService notificationService) {
        this.achievementRepository = achievementRepository;
        this.playerAchievementRepository = playerAchievementRepository;
        this.playerRepository = playerRepository;
        this.notificationService = notificationService;
    }

    public Achievement createAchievement(String name, GameId gameId, String description, String iconUrl, int pointsReward) {
        Achievement achievement = new Achievement(
                new AchievementId(UUID.randomUUID()),
                gameId,
                name,
                description,
                iconUrl,
                pointsReward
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
                NotificationType.NEW_ACHIEVEMENT,
                null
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
}