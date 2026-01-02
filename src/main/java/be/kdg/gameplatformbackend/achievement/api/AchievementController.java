package be.kdg.gameplatformbackend.achievement.api;

import be.kdg.gameplatformbackend.achievement.api.dto.*;
import be.kdg.gameplatformbackend.achievement.application.AchievementService;
import be.kdg.gameplatformbackend.achievement.domain.*;
import be.kdg.gameplatformbackend.games.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/achievements")
public class AchievementController {
    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @PostMapping
    public ResponseEntity<AchievementDto> createAchievement(@RequestBody CreateAchievementRequest request) {
        Achievement achievement = achievementService.createAchievement(
                request.name(),
                new GameId(request.gameId()),
                request.description(),
                request.iconUrl(),
                request.pointsReward()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(AchievementDto.from(achievement));
    }

    @GetMapping
    public ResponseEntity<List<AchievementDto>> getAllAchievements() {
        List<Achievement> achievements = achievementService.getAllAchievements();
        List<AchievementDto> responses = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{achievementId}")
    public ResponseEntity<AchievementDto> getAchievement(@PathVariable UUID achievementId) {
        Achievement achievement = achievementService.getAchievementById(new AchievementId(achievementId));
        return ResponseEntity.ok(AchievementDto.from(achievement));
    }
}

