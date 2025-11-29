package be.kdg.gameplatformbackend.games.infrastructure;

import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.games.domain.GameRepository;
import be.kdg.gameplatformbackend.games.infrastructure.jpa.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class DbGameRepository implements GameRepository {

    private final JpaGameRepository jpaRepository;

    public DbGameRepository(JpaGameRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Game addGame(Game game) {
        JpaGameEntity entity = JpaGameEntity.fromDomain(game);
        jpaRepository.save(entity);
        return game;
    }

    @Override
    public Optional<Game> getGameById(GameId gameId) {
        return jpaRepository.findById(gameId.id())
                .map(JpaGameEntity::toDomain);
    }

    @Override
    public Game saveGame(Game game) {
        JpaGameEntity entity = JpaGameEntity.fromDomain(game);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public List<Game> findAllByIds(List<GameId> gameIds) {
        List<UUID> ids = gameIds.stream().map(GameId::id).collect(Collectors.toList());
        List<JpaGameEntity> entities = jpaRepository.findAllById(ids);
        return entities.stream().map(JpaGameEntity::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Game> findAll() {
        return jpaRepository.findAll().stream()
                .map(JpaGameEntity::toDomain)
                .toList();
    }
}
