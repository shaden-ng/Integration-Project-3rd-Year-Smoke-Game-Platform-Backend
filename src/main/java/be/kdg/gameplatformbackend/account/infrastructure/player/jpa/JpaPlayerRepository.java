package be.kdg.gameplatformbackend.account.infrastructure.player.jpa;


import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface JpaPlayerRepository extends JpaRepository<JpaPlayerEntity, UUID> {

}
