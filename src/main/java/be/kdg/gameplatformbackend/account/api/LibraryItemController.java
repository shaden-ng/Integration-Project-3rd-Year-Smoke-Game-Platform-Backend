package be.kdg.gameplatformbackend.account.api;

import be.kdg.gameplatformbackend.account.application.LibraryItemService;
import be.kdg.gameplatformbackend.account.domain.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.LibraryItemId;
import be.kdg.gameplatformbackend.account.domain.PlayerId;
import be.kdg.gameplatformbackend.shared.domain.GameId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players/{playerId}/library")
public class LibraryItemController {

    private final LibraryItemService libraryItemService;

    public LibraryItemController(LibraryItemService libraryItemService) {
        this.libraryItemService = libraryItemService;
    }

    @PostMapping("/games/{gameId}")
    public ResponseEntity<LibraryItemResponse> addGameToLibrary(
            @PathVariable UUID playerId,
            @PathVariable UUID gameId) {

        PlayerId pId = new PlayerId(playerId);
        GameId gId = new GameId(gameId);

        LibraryItem addedItem = libraryItemService.addGameToLibrary(pId, gId);
        LibraryItemResponse response = mapToResponse(addedItem);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<LibraryItemResponse>> getPlayerLibrary(
            @PathVariable UUID playerId) {

        PlayerId pId = new PlayerId(playerId);
        List<LibraryItem> items = libraryItemService.getPlayerLibrary(pId);
        List<LibraryItemResponse> responses = items.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{itemId}/score")
    public ResponseEntity<LibraryItemResponse> updateScore(
            @PathVariable UUID playerId,
            @PathVariable UUID itemId,
            @RequestBody UpdateScoreRequest request) {

        LibraryItemId libItemId = new LibraryItemId(itemId);
        LibraryItem updatedItem = libraryItemService.updateLibraryItemScore(libItemId, request.score());

        return ResponseEntity.ok(mapToResponse(updatedItem));
    }

    @PutMapping("/{itemId}/playtime")
    public ResponseEntity<LibraryItemResponse> addPlayTime(
            @PathVariable UUID playerId,
            @PathVariable UUID itemId,
            @RequestBody AddPlayTimeRequest request) {

        LibraryItemId libItemId = new LibraryItemId(itemId);
        LibraryItem updatedItem = libraryItemService.addPlayTime(libItemId, request.time());

        return ResponseEntity.ok(mapToResponse(updatedItem));
    }

    @PutMapping("/{itemId}/favourite")
    public ResponseEntity<LibraryItemResponse> toggleFavourite(
            @PathVariable UUID playerId,
            @PathVariable UUID itemId) {

        LibraryItemId libItemId = new LibraryItemId(itemId);
        LibraryItem updatedItem = libraryItemService.toggleFavourite(libItemId);

        return ResponseEntity.ok(mapToResponse(updatedItem));
    }

    private LibraryItemResponse mapToResponse(LibraryItem item) {
        return new LibraryItemResponse(
                item.getId().id(),
                item.getGameId().id(),
                item.getPlayerId().id(),
                item.getPurchaseTime(),
                item.getScore(),
                item.getPlayTime(),
                item.isFavourite()
        );
    }

    record UpdateScoreRequest(String score) {}
    record AddPlayTimeRequest(long time) {}
    record LibraryItemResponse(
            UUID id,
            UUID gameId,
            UUID playerId,
            java.time.LocalDateTime purchaseTime,
            String score,
            long playTime,
            boolean isFavourite
    ) {}
}