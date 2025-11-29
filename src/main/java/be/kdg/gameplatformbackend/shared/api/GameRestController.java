package be.kdg.gameplatformbackend.shared.api;

import be.kdg.gameplatformbackend.shared.api.dto.GameDto;
import be.kdg.gameplatformbackend.shared.application.GameService;
import be.kdg.gameplatformbackend.shared.domain.Game;
import be.kdg.gameplatformbackend.shared.domain.GameId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameRestController {
    private final GameService gameService;

    public GameRestController(GameService gameService) {
       this.gameService=gameService;
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames(){
        List<GameDto> gameDtos = gameService.getAll().stream().map(entity ->
                new GameDto(entity.getGameId().id(),
                        entity.getName(),
                        entity.getDescription(),
                        entity.getPrice(),
                        entity.getUrl())).toList();
        return new ResponseEntity<>(gameDtos, HttpStatus.OK);
    }
    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> get(@PathVariable UUID gameId){
        Game game = gameService.get(new GameId(gameId));
        return ResponseEntity.ok(GameDto.from(game));
    }
}
