package be.kdg.gameplatformbackend.account.application;

import be.kdg.gameplatformbackend.account.api.dtos.LibraryItemResponse;
import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItemId;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.domain.statistic.Statistic;
import be.kdg.gameplatformbackend.account.domain.statistic.StatisticId;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.achievement.domain.AchievementRepository;
import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.achievement.application.AchievementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
public class LibraryItemService {

    private final PlayerRepository playerRepository;
    private final GameApi gameApi;
    private final LibraryItemRepository libraryItemRepository;
    private final AchievementRepository achievementRepository;
    private final AchievementService achievementService;

    private static final Map<String, String> CUSTOM_LIBRARY_IMAGES = Map.of(
            "bbbb2222-2222-2222-2222-bbbbbbbbbbbb", "https://sjc1.vultrobjects.com/cucdn/gallery-44/art/loztotk-vertical-key-art.jpg",
            "aaaa1111-1111-1111-1111-aaaaaaaaaaaa", "https://i0.wp.com/www.3wallpapers.fr/wp-content/uploads/2013/02/Mario-and-Friends-3Wallpapers-iPhone-5.jpg?ssl=1",
            "eeee5555-5555-5555-5555-eeeeeeeeeeee", "https://cms-assets.unrealengine.com/cm6l5gfpm05kr07my04cqgy2x/cmiyqyj665uz207ojo1hsaapw"
    );


    public LibraryItemService(PlayerRepository playerRepository, GameApi gameApi,
                              LibraryItemRepository libraryItemRepository,
                              AchievementRepository achievementRepository,
                              AchievementService achievementService) {
        this.playerRepository = playerRepository;
        this.gameApi = gameApi;
        this.libraryItemRepository = libraryItemRepository;
        this.achievementRepository = achievementRepository;
        this.achievementService = achievementService;
    }


    public LibraryItem addGameToLibrary(PlayerId playerId, GameId gameId) {
        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        GameDto gameInfo = gameApi.getGameInfo(gameId);

        boolean alreadyOwned = libraryItemRepository.findByPlayerId(playerId)
                .stream()
                .anyMatch(item -> item.getGameId().equals(gameId));

        if (alreadyOwned) {
            throw new IllegalStateException("Player already owns the game: " + gameId);
        }

        LibraryItemId libraryItemId = new LibraryItemId(UUID.randomUUID());
        Statistic statistics = new Statistic(
                new StatisticId(UUID.randomUUID()),
                libraryItemId,
                0, 0, 0
        );

        String libraryImage = CUSTOM_LIBRARY_IMAGES.getOrDefault(
                gameId.id().toString(),
                gameInfo.displayImage()
        );

        LibraryItem libraryItem = new LibraryItem(
                libraryItemId,
                gameId,
                playerId,
                LocalDateTime.now(),
                "0",
                libraryImage,
                gameInfo.screenshots(),
                0L,
                false,
                statistics
        );

        return libraryItemRepository.addLibraryItem(libraryItem);
    }

    @Transactional(readOnly = true)
    public List<LibraryItem> getPlayerLibrary(PlayerId playerId) {
        playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));
        return libraryItemRepository.findByPlayerId(playerId);
    }

    public LibraryItem updateLibraryItemScore(LibraryItemId itemId, String score) {
        LibraryItem item = libraryItemRepository.getLibraryItemById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Library item not found: " + itemId));

        item.updateScore(score);
        return libraryItemRepository.saveLibraryItem(item);
    }

    public LibraryItem addPlayTime(LibraryItemId itemId, long time) {
        LibraryItem item = libraryItemRepository.getLibraryItemById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Library item not found: " + itemId));

        // first time check for achievement
        boolean isFirstTimePlaying = item.getPlayTime() == 0 && time > 0;

        item.addPlayTime(time);
        LibraryItem savedItem = libraryItemRepository.saveLibraryItem(item);

        // get first step achievement
        if (isFirstTimePlaying) {
            unlockFirstStepsAchievement(item.getPlayerId(), item.getGameId());
        }

        return savedItem;
    }

    private void unlockFirstStepsAchievement(PlayerId playerId, GameId gameId) {
        try {
            // Find the "First Steps" achievement for this game
            List<Achievement> gameAchievements = achievementRepository.getAchievementsByGameId(gameId);

            gameAchievements.stream()
                    .filter(achievement -> "First Steps".equalsIgnoreCase(achievement.getName()))
                    .findFirst()
                    .ifPresent(achievement -> {
                        // Check if player already has this achievement
                        if (!achievementService.hasPlayerUnlockedAchievement(playerId, achievement.getId())) {
                            achievementService.unlockAchievement(playerId, achievement.getId(),LocalDateTime.now());
                        }
                    });
        } catch (Exception e) {
            System.err.println("Failed to unlock First Steps achievement: " + e.getMessage());
        }
    }

    public LibraryItem toggleFavourite(LibraryItemId itemId) {
        LibraryItem item = libraryItemRepository.getLibraryItemById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Library item not found: " + itemId));

        item.toggleFavourite();
        return libraryItemRepository.saveLibraryItem(item);
    }

    public List<LibraryItemResponse> getPlayerLibraryWithGameNames(PlayerId playerId) {
        playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        List<LibraryItem> items = libraryItemRepository.findByPlayerId(playerId);

        return items.stream()
                .map(item -> gameApi.getGameInfoOptional(item.getGameId())
                        .map(gameInfo -> LibraryItemResponse.mapToResponse(item, gameInfo.name()))
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Check if player has any purchases (for analytics first purchase tracking)
     */
    public boolean hasAnyPurchases(PlayerId playerId) {
        return !libraryItemRepository.findByPlayerId(playerId).isEmpty();
    }
}