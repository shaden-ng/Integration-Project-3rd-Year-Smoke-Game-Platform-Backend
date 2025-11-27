package be.kdg.gameplatformbackend.shared.api;

import be.kdg.gameplatformbackend.shared.api.dto.GameDto;
import be.kdg.gameplatformbackend.shared.application.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameRestController {
    private final GameService gameService;

    public GameRestController(GameService gameService) {
       this.gameService=gameService;
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames(){
        List<GameDto> gameDtos = gameService.getAll().stream.map(
                game -> new GameDto //convert to dto
        )
    }
}
