package be.kdg.gameplatformbackend.account.infrastructure.player;

import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.infrastructure.player.jpa.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Repository
public class DbPlayerRepository implements PlayerRepository {

    private final JpaPlayerRepository jpaRepository;

    public DbPlayerRepository(JpaPlayerRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Player addPlayer(Player player) {
        JpaPlayerEntity entity = JpaPlayerEntity.fromDomain(player);
        jpaRepository.save(entity);
        return player;
    }

    @Override
    public Optional<Player> getPlayerById(PlayerId playerId) {
        return jpaRepository.findById(playerId.id())
                .map(JpaPlayerEntity::toDomain);
    }

    @Override
    public Player savePlayer(Player player) {
        JpaPlayerEntity entity = JpaPlayerEntity.fromDomain(player);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public List<Player> findAllByIds(List<PlayerId> playerIds) {
        List<UUID> ids = playerIds.stream().map(PlayerId::id).collect(toList());
        List<JpaPlayerEntity> entities = jpaRepository.findAllById(ids);
        return entities.stream().map(JpaPlayerEntity::toDomain).collect(toList());
    }

    @Override
    public List<Player> getPlayersExcluding(Player player) {

        return jpaRepository.findAll().stream()
                .filter(entity -> !entity.getId().equals(player.getId().id()))
                .map(JpaPlayerEntity::toDomain)
                .toList();
    }
}

