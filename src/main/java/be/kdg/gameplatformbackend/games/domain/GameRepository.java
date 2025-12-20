package be.kdg.gameplatformbackend.games.domain;

import be.kdg.gameplatformbackend.games.GameId;

import java.util.List;
import java.util.Optional;

public interface GameRepository {

    Game addGame(Game game);

    Optional<Game> getGameById(GameId gameId);

    Game saveGame(Game game);

    List<Game> findAllByIds(List<GameId> gameIds);

    List<Game> findAll();
}
