package be.kdg.gameplatformbackend.account.api;

import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/players/{playerId}/basket")
public class BasketController {

    private final BasketService basketService;

    public BasketController(BasketService basketService) {
        this.basketService = basketService;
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
