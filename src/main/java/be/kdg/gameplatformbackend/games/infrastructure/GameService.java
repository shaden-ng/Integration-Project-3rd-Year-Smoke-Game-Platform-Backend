package be.kdg.gameplatformbackend.games.infrastructure;

import be.kdg.gameplatformbackend.shared.domain.Game;
import be.kdg.gameplatformbackend.shared.domain.GameId;
import be.kdg.gameplatformbackend.shared.domain.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class GameService {

    private static final Logger logger = LoggerFactory.getLogger(GameService.class);

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public Game registerGame(GameId gameId, String name, String description, BigDecimal price,
                             String gameServiceUrl, int minPlayers, int maxPlayers) {

        logger.info("Registering game: {} with ID: {}", name, gameId);

        if (gameRepository.getGameById(gameId).isPresent()) {
            throw new IllegalArgumentException("Game with ID " + gameId + " already registered");
        }

        Game game = new Game(gameId, name, description, price, gameServiceUrl, minPlayers, maxPlayers);

        gameRepository.addGame(game);
        logger.info("Game registered successfully: {}", name);

        return game;
    }

    public Game getGameById(GameId gameId) {
        return gameRepository.getGameById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found: " + gameId));
    }

    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }
}