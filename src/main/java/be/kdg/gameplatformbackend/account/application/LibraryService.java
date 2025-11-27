package be.kdg.gameplatformbackend.account.application;


import be.kdg.gameplatformbackend.account.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class LibraryService {

    private final PlayerRepository playerRepository;
    private final GameRepository gameRepository;

    // Add a game to a player's library
    public void addGameToPlayer(UUID playerId, UUID gameId) {
        Player player = playerRepository.getPlayerById(new PlayerId(playerId))
                .orElseThrow(() -> new IllegalArgumentException("Player not found"));

        Game game = gameRepository.getGameById(new GameId(gameId))
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));

        LibraryItem newItem = new LibraryItem(
                new LibraryItemId(UUID.randomUUID()),
                game.getGameId().id(),
                LocalDateTime.now(),
                null,
                0,
                false,
                null
        );

        player.addGameToLibrary(newItem);

        playerRepository.savePlayer(player);
    }

    @Transactional(readOnly = true)
    public List<LibraryItem> getPlayerLibrary(UUID playerId) {
        Player player = playerRepository.getPlayerById(new PlayerId(playerId))
                .orElseThrow(() -> new IllegalArgumentException("Player not found"));

        return player.getLibrary();
    }
}

