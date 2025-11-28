package be.kdg.gameplatformbackend.lobby.infrastructure.lobby.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import be.kdg.gameplatformbackend.lobby.domain.LobbyState;
import java.util.List;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {
    List<JpaLobbyEntity> findByState(LobbyState state);
    List<JpaLobbyEntity> findByGameId(UUID gameId);
}
