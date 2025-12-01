package be.kdg.gameplatformbackend.account.infrastructure.basket;

import be.kdg.gameplatformbackend.account.domain.BasketRepository;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.account.infrastructure.basket.jpa.JpaBasketEntity;
import be.kdg.gameplatformbackend.account.infrastructure.basket.jpa.JpaBasketRepository;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class DbBasketRepository implements BasketRepository {
    private final JpaBasketRepository jpaBasketRepository;

    public DbBasketRepository(JpaBasketRepository jpaBasketRepository) {
        this.jpaBasketRepository = jpaBasketRepository;
    }

    @Override
    public Basket findByPlayerId(PlayerId playerId) {
        return jpaBasketRepository.findByPlayerId(playerId.id())
                .map(JpaBasketEntity::toDomain)
                .orElseThrow(() -> new NotFoundException("Basket for player " + playerId.id() + " not found."));
    }

    @Override
    public void save(Basket basket) {
        jpaBasketRepository.save(JpaBasketEntity.fromDomain(basket));
    }

    @Override
    public Basket findById(BasketId basketId) {
        return jpaBasketRepository.findById(basketId.id()).map(JpaBasketEntity::toDomain)
                .orElseThrow(() -> new NotFoundException("Basket with id " + basketId.id() + " not found."));
    }
}
