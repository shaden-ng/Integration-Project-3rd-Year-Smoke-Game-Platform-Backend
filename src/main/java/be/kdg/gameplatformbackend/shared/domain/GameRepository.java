package be.kdg.gameplatformbackend.shared.domain;

import java.util.List;
import java.util.Optional;

public interface GameRepository {

    Game addGame(Game game);

    Optional<Game> getGameById(GameId gameId);

    Game saveGame(Game game);

    List<Game> findAllByIds(List<GameId> gameIds);

    List<Game> findAll();
}

