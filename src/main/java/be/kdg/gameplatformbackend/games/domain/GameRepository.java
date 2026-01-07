package be.kdg.gameplatformbackend.games.domain;

import be.kdg.gameplatformbackend.games.GameId;

import java.util.List;
import java.util.Optional;

public interface GameRepository {

    void addGame(Game game);

    Optional<Game> getGameById(GameId gameId);

    Game saveGame(Game game);

    List<Game> findAll();
}
