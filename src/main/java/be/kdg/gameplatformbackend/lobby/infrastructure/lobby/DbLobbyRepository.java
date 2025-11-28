package be.kdg.gameplatformbackend.lobby.infrastructure.lobby;

import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.infrastructure.lobby.jpa.*;
import be.kdg.gameplatformbackend.shared.domain.GameId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbLobbyRepository implements LobbyRepository {

    private final JpaLobbyRepository jpaRepository;

    public DbLobbyRepository(JpaLobbyRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Lobby createLobby(Lobby lobby) {
        JpaLobbyEntity entity = JpaLobbyEntity.fromDomain(lobby);
        jpaRepository.save(entity);
        return lobby;
    }

    @Override
    public Optional<Lobby> getLobbyById(LobbyId lobbyId) {
        return jpaRepository.findById(lobbyId.id())
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public Lobby saveLobby(Lobby lobby) {
        JpaLobbyEntity entity = JpaLobbyEntity.fromDomain(lobby);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public List<Lobby> findByState(LobbyState state) {
        return jpaRepository.findByState(state).stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public List<Lobby> findByGameId(GameId gameId) {
        return jpaRepository.findByGameId(gameId.id()).stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteLobby(LobbyId lobbyId) {
        jpaRepository.deleteById(lobbyId.id());
    }
}