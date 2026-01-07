package be.kdg.gameplatformbackend.account.api;

import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.application.LibraryItemService;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PlayerApiImpl implements PlayerApi {

    private final PlayerRepository playerRepository;
    private final LibraryItemService libraryItemService;

    public PlayerApiImpl(PlayerRepository playerRepository, LibraryItemService libraryItemService) {
        this.playerRepository = playerRepository;
        this.libraryItemService = libraryItemService;
    }

    @Override
    public PlayerInfo getPlayerInfo(PlayerId playerId) {
        Player player = playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        return new PlayerInfo(
                player.getId().id(),
                player.getUserName(),
                player.getProfilePicture(),
                player.getPoints()
        );
    }

    @Override
    public boolean playerOwnsGame(PlayerId playerId, GameId gameId) {
        return libraryItemService.getPlayerLibrary(playerId)
                .stream()
                .anyMatch(item -> item.getGameId().equals(gameId));
    }

    @Override
    public List<PlayerInfo> getPlayersInfo(List<PlayerId> ids) {
        return ids.stream()
                .map(playerRepository::getPlayerById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(player -> new PlayerInfo(
                        player.getId().id(),
                        player.getUserName(),
                        player.getProfilePicture(),
                        player.getPoints()
                ))
                .toList();
    }

    @Override
    public boolean playerExists(PlayerId playerId) {
        return playerRepository.getPlayerById(playerId).isPresent();
    }
}
