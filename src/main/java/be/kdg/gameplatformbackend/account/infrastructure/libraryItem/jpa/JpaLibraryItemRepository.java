package be.kdg.gameplatformbackend.account.infrastructure.libraryItem.jpa;

import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface JpaLibraryItemRepository extends JpaRepository<JpaLibraryItemEntity, UUID> {
    List<JpaLibraryItemEntity> findByPlayerId(UUID playerId);
    boolean existsByPlayerIdAndGameId(UUID playerId, UUID gameId);

}
