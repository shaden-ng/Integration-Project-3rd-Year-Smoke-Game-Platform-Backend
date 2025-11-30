package be.kdg.gameplatformbackend.account.infrastructure.basket.jpa;

import be.kdg.gameplatformbackend.account.infrastructure.player.jpa.JpaPlayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaBasketRepository extends JpaRepository<JpaBasketEntity, UUID> {
    Optional<JpaBasketEntity> findByPlayerId(UUID playerId);
}
