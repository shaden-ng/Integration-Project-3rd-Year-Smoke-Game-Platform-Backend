package be.kdg.gameplatformbackend.account.domain;


import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;

public interface BasketRepository {

    Basket findByPlayerId(PlayerId playerId);
    void save(Basket basket);

    Basket findById(BasketId basketId);
}
