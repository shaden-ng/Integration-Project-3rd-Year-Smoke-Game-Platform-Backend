package be.kdg.gameplatformbackend.account.infrastructure.libraryItem;

import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItemId;
import be.kdg.gameplatformbackend.account.domain.LibraryItemRepository;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.account.infrastructure.libraryItem.jpa.*;
import be.kdg.gameplatformbackend.games.domain.GameId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class DbLibraryItemRepository implements LibraryItemRepository {

    private final JpaLibraryItemRepository jpaRepository;

    public DbLibraryItemRepository(JpaLibraryItemRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }


    @Override
    public LibraryItem addLibraryItem(LibraryItem item) {
        JpaLibraryItemEntity entity = JpaLibraryItemEntity.fromDomain(item);
        jpaRepository.save(entity);
        return item;
    }

    @Override
    public Optional<LibraryItem> getLibraryItemById(LibraryItemId itemId) {
        return jpaRepository.findById(itemId.id())
                .map(JpaLibraryItemEntity::toDomain);
    }

    @Override
    public LibraryItem saveLibraryItem(LibraryItem item) {
        JpaLibraryItemEntity entity = JpaLibraryItemEntity.fromDomain(item);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public List<LibraryItem> findAllByIds(List<LibraryItemId> itemIds) {
        List<UUID> ids = itemIds.stream().map(LibraryItemId::id).collect(Collectors.toList());
        List<JpaLibraryItemEntity> entities = jpaRepository.findAllById(ids);
        return entities.stream().map(JpaLibraryItemEntity::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<LibraryItem> findByPlayerId(PlayerId playerId) {
        return jpaRepository.findByPlayerId(playerId.id())
                .stream()
                .map(JpaLibraryItemEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteLibraryItem(LibraryItemId itemId) {
        jpaRepository.deleteById(itemId.id());
    }

    @Override
    public boolean existsByPlayerIdAndGameId(PlayerId playerId, GameId gameId) {
        return jpaRepository.existsByPlayerIdAndGameId(playerId.id(), gameId.id());
    }
}
