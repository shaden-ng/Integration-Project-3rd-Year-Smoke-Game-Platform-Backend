package be.kdg.gameplatformbackend.account.api;

import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/players/{playerId}/basket")
public class BasketController {

    private final BasketService basketService;

    public BasketController(BasketService basketService) {
        this.basketService = basketService;
    }

    @GetMapping
    public ResponseEntity<BasketDto> getBasket(@PathVariable("playerId") UUID playerId){
        BasketDto dto = basketService.getBasket(new PlayerId(playerId));
        return ResponseEntity.ok(dto);
    }

    @PostMapping("{gameId}")
    public void addGameToBasket(@PathVariable("playerId") UUID playerId,
                                @PathVariable("gameId") UUID gameId) {
        basketService.addToBasket(new PlayerId(playerId), new GameId(gameId));
    }

    @DeleteMapping("{gameId}")
    public void removeGameFromBasket(@PathVariable("playerId") UUID playerId,
                                     @PathVariable("gameId") UUID gameId){
        basketService.removeFromBasket(new PlayerId(playerId), new GameId(gameId));
    }
}
