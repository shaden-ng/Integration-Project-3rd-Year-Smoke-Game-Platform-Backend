package be.kdg.gameplatformbackend.account.infrastructure.basket;

import be.kdg.gameplatformbackend.account.domain.BasketRepository;
import be.kdg.gameplatformbackend.account.infrastructure.basket.jpa.JpaBasketRepository;
import org.springframework.stereotype.Repository;

@Repository
public class DbBasketRepository implements BasketRepository {
    private final JpaBasketRepository jpaBasketRepository;

    public DbBasketRepository(JpaBasketRepository jpaBasketRepository) {
        this.jpaBasketRepository = jpaBasketRepository;
    }



}
