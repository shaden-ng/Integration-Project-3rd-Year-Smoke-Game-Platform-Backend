package be.kdg.gameplatformbackend.account.infrastructure.basket.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "baskets")
@Getter
public class JpaBasketEntity {
    @Id
    private Long id;



}
