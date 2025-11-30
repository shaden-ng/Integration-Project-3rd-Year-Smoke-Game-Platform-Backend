package be.kdg.gameplatformbackend.account.application;

import be.kdg.gameplatformbackend.account.domain.BasketRepository;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class BasketService {
    private final BasketRepository basketRepository;

    public BasketService(BasketRepository basketRepository) {
        this.basketRepository = basketRepository;
    }


    public void addToBasket(PlayerId playerId, GameId gameId) {
        Basket basket = basketRepository.findByPlayerId(playerId);
        basket.addGame(gameId);
        basketRepository.save(basket);
    }

    public void removeFromBasket(PlayerId playerId, GameId gameId) {
        Basket basket = basketRepository.findByPlayerId(playerId);
        basket.removeGame(gameId);
        basketRepository.save(basket);
    }
}
