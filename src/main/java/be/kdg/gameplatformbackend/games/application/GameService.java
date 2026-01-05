package be.kdg.gameplatformbackend.games.application;

import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.domain.GameRepository;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GameService {

    private static final Logger logger = LoggerFactory.getLogger(GameService.class);

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public Game registerGame(GameId gameId, String name, String description, BigDecimal price,
                             String gameServiceUrl, int minPlayers, int maxPlayers, String displayImage, String bannerImage,
                             String[] screenshots,
                             String[] requirements, String[] features,
                             String developer,
                             LocalDateTime releaseDate, boolean isDirectUrl) {

        logger.info("Registering game {} with ID: {}", name, gameId);

        if (gameRepository.getGameById(gameId).isPresent()) {
            throw new IllegalArgumentException("Game with ID " + gameId + " already registered");
        }

        Game game = new Game(gameId, name, description, price, gameServiceUrl,
                minPlayers, maxPlayers, displayImage, bannerImage, screenshots,
                requirements, features,
                developer, releaseDate, isDirectUrl);

        gameRepository.addGame(game);
        logger.info("Game registered successfully: {}", name);

        return game;
    }

    public Game getGameById(GameId gameId) {
        return gameRepository.getGameById(gameId).orElseThrow(() -> new NotFoundException("Game Not Found with ID " + gameId));
    }

    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    public Optional<Game> getGameByIdOptional(GameId gameId) {
        return gameRepository.getGameById(gameId);
    }
}
