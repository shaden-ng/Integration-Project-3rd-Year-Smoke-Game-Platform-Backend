package be.kdg.gameplatformbackend.lobby.infrastructure.match.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import be.kdg.gameplatformbackend.lobby.domain.GameStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaMatchRepository extends JpaRepository<JpaMatchEntity, UUID> {
    List<JpaMatchEntity> findAllByLobbyId(UUID lobbyId);
    Optional<JpaMatchEntity> findByLobbyId(UUID lobbyId);
    Optional<JpaMatchEntity> findByGameInstanceId(UUID gameInstanceId);
    List<JpaMatchEntity> findByStatus(GameStatus status);
}