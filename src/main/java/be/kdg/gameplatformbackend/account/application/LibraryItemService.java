package be.kdg.gameplatformbackend.account.application;

import be.kdg.gameplatformbackend.account.api.dtos.LibraryItemResponse;
import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItemId;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.account.domain.statistic.Statistic;
import be.kdg.gameplatformbackend.account.domain.statistic.StatisticId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.shared.api.game.GameApi;
import be.kdg.gameplatformbackend.shared.api.game.GameInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LibraryItemService {

    private final PlayerRepository playerRepository;
    private final GameApi gameApi;
    private final LibraryItemRepository libraryItemRepository;

    public LibraryItemService(PlayerRepository playerRepository, GameApi gameApi,
                              LibraryItemRepository libraryItemRepository) {
        this.playerRepository = playerRepository;
        this.gameApi = gameApi;
        this.libraryItemRepository = libraryItemRepository;
    }

    public LibraryItem addGameToLibrary(PlayerId playerId, GameId gameId) {
        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        GameInfo gameInfo = gameApi.getGameInfo(gameId);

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

        LibraryItem libraryItem = new LibraryItem(
                libraryItemId,
                gameId,
                playerId,
                LocalDateTime.now(),
                "0",
                gameInfo.displayImage(),
                gameInfo.screenshots(),
                0L,
                false,
                statistics
        );

        LibraryItem savedItem = libraryItemRepository.addLibraryItem(libraryItem);
        return savedItem;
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

        item.addPlayTime(time);
        return libraryItemRepository.saveLibraryItem(item);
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
                .map(item -> {
                    GameInfo gameInfo = gameApi.getGameInfo(item.getGameId());
                    return LibraryItemResponse.mapToResponse(item, gameInfo.name());
                })
                .toList();
    }
}