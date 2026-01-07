package be.kdg.gameplatformbackend.account.api;

import be.kdg.gameplatformbackend.account.api.dtos.PlayerResponse;
import be.kdg.gameplatformbackend.account.application.LibraryItemService;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.identity.AuthenticationUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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


    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()") //security tegen anonieme gebruiker
    public ResponseEntity<PlayerResponse> getCurrentPlayer() {
        PlayerId playerId = AuthenticationUtil.getCurrentPlayerId();

        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalStateException("Authenticated player not found"));

        PlayerResponse response = new PlayerResponse(
                player.getId().id(),
                player.getUserName(),
                player.getEmail(),
                player.getProfilePicture()
        );

        return ResponseEntity.ok(response);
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


    @GetMapping("/me/owns-game/{gameId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Boolean> currentPlayerOwnsGame(@PathVariable UUID gameId) {
        PlayerId playerId = AuthenticationUtil.getCurrentPlayerId();
        GameId gId = new GameId(gameId);

        boolean owns = libraryItemService.getPlayerLibrary(playerId)
                .stream()
                .anyMatch(item -> item.getGameId().equals(gId));

        return ResponseEntity.ok(owns);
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

    @GetMapping("except/{playerId}")
    public ResponseEntity<List<PlayerResponse>> getPlayersExcluding(
            @PathVariable UUID playerId
    ) {
        Player player = playerRepository.getPlayerById(new PlayerId(playerId))
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        List<PlayerResponse> response = playerRepository
                .getPlayersExcluding(player)
                .stream()
                .map(p -> new PlayerResponse(
                        p.getId().id(),
                        p.getUserName(),
                        p.getEmail(),
                        p.getProfilePicture()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }
}