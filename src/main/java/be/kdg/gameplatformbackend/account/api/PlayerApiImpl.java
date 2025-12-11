package be.kdg.gameplatformbackend.account.api;

import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.application.LibraryItemService;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import org.springframework.stereotype.Component;

@Component
public class PlayerApiImpl implements PlayerApi {

    private final PlayerRepository playerRepository;
    private final LibraryItemService libraryItemService;

    public PlayerApiImpl(PlayerRepository playerRepository, LibraryItemService libraryItemService) {
        this.playerRepository = playerRepository;
        this.libraryItemService = libraryItemService;
    }

    //TODO players from our repo or keycloak's database?
    @Override
    public PlayerInfo getPlayerInfo(PlayerId playerId) {
        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        return new PlayerInfo(
                player.getUserName(),
                player.getProfilePicture()
        );
    }

    @Override
    public boolean playerOwnsGame(PlayerId playerId, GameId gameId) {
        return libraryItemService.getPlayerLibrary(playerId)
                .stream()
                .anyMatch(item -> item.getGameId().equals(gameId));
    }
}
