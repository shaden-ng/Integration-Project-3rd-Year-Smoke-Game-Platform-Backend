package be.kdg.gameplatformbackend.games.api;

import be.kdg.gameplatformbackend.games.api.dto.GameResponse;
import be.kdg.gameplatformbackend.games.api.dto.RegisterGameRequest;
import be.kdg.gameplatformbackend.games.infrastructure.GameService;
import be.kdg.gameplatformbackend.shared.domain.Game;
import be.kdg.gameplatformbackend.shared.domain.GameId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/register")
    public ResponseEntity<GameResponse> registerGame(@RequestBody RegisterGameRequest request) {
        Game game = gameService.registerGame(
                new GameId(request.id()),
                request.name(),
                request.description(),
                request.price(),
                request.gameServiceUrl(),
                request.minPlayers(),
                request.maxPlayers()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(GameResponse.from(game));
    }

    @GetMapping
    public ResponseEntity<List<GameResponse>> getAllGames() {
        List<Game> games = gameService.getAllGames();
        List<GameResponse> responses = games.stream()
                .map(GameResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameResponse> getGame(@PathVariable UUID gameId) {

        Game game = gameService.getGameById(new GameId(gameId));
        return ResponseEntity.ok(GameResponse.from(game));
    }

}
//TODO Should this be in shared folder or not?