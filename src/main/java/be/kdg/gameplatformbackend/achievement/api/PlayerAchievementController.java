package be.kdg.gameplatformbackend.achievement.api;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.achievement.api.dto.*;
import be.kdg.gameplatformbackend.achievement.application.AchievementService;
import be.kdg.gameplatformbackend.achievement.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players/{playerId}/achievements")
public class PlayerAchievementController {
    private final AchievementService achievementService;

    public PlayerAchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @PostMapping("/unlock")
    public ResponseEntity<PlayerAchievementResponse> unlockAchievement(
            @PathVariable UUID playerId,
            @RequestBody UnlockAchievementRequest request) {

        PlayerAchievement playerAchievement = achievementService.unlockAchievement(
                new PlayerId(playerId),
                new AchievementId(request.achievementId()),
                LocalDateTime.now()
        );

        Achievement achievement = achievementService.getAchievementById(playerAchievement.getAchievementId());
        PlayerAchievementResponse response = PlayerAchievementResponse.from(
                playerAchievement,
                AchievementDto.from(achievement)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PlayerAchievementResponse>> getPlayerAchievements(@PathVariable UUID playerId) {
        PlayerId pId = new PlayerId(playerId);
        List<PlayerAchievement> playerAchievements = achievementService.getPlayerAchievements(pId);

        List<PlayerAchievementResponse> responses = playerAchievements.stream()
                .map(pa -> {
                    Achievement achievement = achievementService.getAchievementById(pa.getAchievementId());
                    return PlayerAchievementResponse.from(pa, AchievementDto.from(achievement));
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{achievementId}/unlocked")
    public ResponseEntity<Boolean> hasPlayerUnlockedAchievement(
            @PathVariable UUID playerId,
            @PathVariable UUID achievementId) {

        boolean unlocked = achievementService.hasPlayerUnlockedAchievement(
                new PlayerId(playerId),
                new AchievementId(achievementId)
        );

        return ResponseEntity.ok(unlocked);
    }

    @GetMapping("/progress")
    public ResponseEntity<List<AchievementProgressResponse>> getPlayerProgress(@PathVariable UUID playerId) {
        PlayerId playerIdObj = new PlayerId(playerId);
        List<PlayerAchievementProgress> progress = achievementService.getPlayerProgress(playerIdObj);

        List<AchievementProgressResponse> response = progress.stream()
                .map(p -> {
                    Achievement achievement = achievementService.getAchievementById(p.getAchievementId());
                    return new AchievementProgressResponse(
                            p.getAchievementId().id(),
                            achievement.getName(),
                            p.getCurrentProgress(),
                            p.getTargetProgress(),
                            p.getProgressPercentage()
                    );
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}