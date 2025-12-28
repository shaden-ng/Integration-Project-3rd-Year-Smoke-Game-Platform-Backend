package be.kdg.gameplatformbackend.friendship.infrastructure.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    @Query("""
        SELECT CASE WHEN COUNT(f) > 0 THEN TRUE ELSE FALSE END
        FROM JpaFriendshipEntity f
        WHERE (f.sender = :sender AND f.receiver = :receiver)
           OR (f.sender = :receiver AND f.receiver = :sender)
    """)
    boolean existsFriendship(@Param("sender") UUID sender, @Param("receiver") UUID receiver);

    @Query("""
        SELECT f
        FROM JpaFriendshipEntity f
        WHERE (f.sender = :sender AND f.receiver = :receiver)
           OR (f.sender = :receiver AND f.receiver = :sender)
    """)
    Optional<JpaFriendshipEntity> findFriendship(
            @Param("sender") UUID sender,
            @Param("receiver") UUID receiver
    );

    @Query("""
        SELECT f
        FROM JpaFriendshipEntity f
        WHERE (f.sender = :playerId OR f.receiver = :playerId)
           AND f.status = 'ACCEPTED'
    """)
    List<JpaFriendshipEntity> getAllAcceptedFriendship(@Param("playerId") UUID playerId);
}
