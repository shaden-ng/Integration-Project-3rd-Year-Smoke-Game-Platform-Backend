package be.kdg.gameplatformbackend.friendship.infrastructure.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    boolean existsBySenderIdAndReceiverIdOrSenderIdAndReceiverId(PlayerId senderId, PlayerId receiverId, PlayerId receiverId1, PlayerId senderId1);
}
