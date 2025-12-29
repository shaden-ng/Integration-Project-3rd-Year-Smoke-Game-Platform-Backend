package be.kdg.gameplatformbackend.account.api;

import be.kdg.gameplatformbackend.account.api.dtos.PlayerResponse;
import be.kdg.gameplatformbackend.account.application.LibraryItemService;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerRepository playerRepository;
    private final LibraryItemService libraryItemService;

    public PlayerController(PlayerRepository playerRepository, LibraryItemService libraryItemService) {
        this.playerRepository = playerRepository;
        this.libraryItemService = libraryItemService;
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerResponse> getPlayer(@PathVariable UUID playerId) {
        Player player = playerRepository.getPlayerById(new PlayerId(playerId))
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        PlayerResponse response = new PlayerResponse(
                player.getId().id(),
                player.getUserName(),
                player.getEmail(),
                player.getProfilePicture()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{playerId}/owns-game/{gameId}")
    public ResponseEntity<Boolean> playerOwnsGame(
            @PathVariable UUID playerId,
            @PathVariable UUID gameId) {

        PlayerId pId = new PlayerId(playerId);
        GameId gId = new GameId(gameId);

        boolean owns = libraryItemService.getPlayerLibrary(pId)
                .stream()
                .anyMatch(item -> item.getGameId().equals(gId));

        return ResponseEntity.ok(owns);
    }
}
