package be.kdg.gameplatformbackend.account.domain;


import be.kdg.gameplatformbackend.account.domain.player.*;

public interface BasketRepository {

    Basket findByPlayerId(PlayerId playerId);
    void save(Basket basket);

    Basket findById(BasketId basketId);
}
