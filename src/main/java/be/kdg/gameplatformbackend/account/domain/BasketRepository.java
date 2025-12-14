package be.kdg.gameplatformbackend.account.domain;


import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;

import java.util.Optional;

public interface BasketRepository {

    Optional<Basket> findByPlayerId(PlayerId playerId);
    void save(Basket basket);

    Optional<Basket> findById(BasketId basketId);
}
