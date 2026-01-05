package be.kdg.gameplatformbackend.games.api;

import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.games.application.GameService;
import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.GameId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/register")
    public ResponseEntity<GameDto> registerGame(@RequestBody GameDto request) {
        Game game = gameService.registerGame(
                new GameId(request.id()),
                request.name(),
                request.description(),
                request.price(),
                request.gameServiceUrl(),
                request.minPlayers(),
                request.maxPlayers(),
                request.bannerImage(),
                request.displayImage(),
                request.screenshots(),
                request.requirements(),
                request.features(),
                request.developer(),
                request.releaseDate(),
                request.isDirectUrl()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(GameDto.from(game));
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames() {
        List<Game> games = gameService.getAllGames();
        List<GameDto> responses = games.stream()
                .map(GameDto::from)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(@PathVariable UUID gameId) {
        Game game = gameService.getGameById(new GameId(gameId));
        return ResponseEntity.ok(GameDto.from(game));
    }
}