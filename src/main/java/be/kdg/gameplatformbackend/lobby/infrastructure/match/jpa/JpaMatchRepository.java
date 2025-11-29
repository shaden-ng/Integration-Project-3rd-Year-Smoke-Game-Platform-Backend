package be.kdg.gameplatformbackend.lobby.infrastructure.match.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import be.kdg.gameplatformbackend.lobby.domain.GameStatus;
import java.util.List;
import java.util.UUID;

@Repository
public interface JpaMatchRepository extends JpaRepository<JpaMatchEntity, UUID> {
    List<JpaMatchEntity> findByLobbyId(UUID lobbyId);
    List<JpaMatchEntity> findByStatus(GameStatus status);
}