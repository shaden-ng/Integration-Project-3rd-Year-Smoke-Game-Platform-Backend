package be.kdg.gameplatformbackend.friendship.infrastructure.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    boolean existsBySenderAndReceiverOrSenderAndReceiver(UUID sender, UUID receiver, UUID sender2, UUID receiver2);

    Friendship getBySenderAndReceiverOrSenderAndReceiver(UUID sender, UUID receiver, UUID sender2, UUID receiver2);
}
