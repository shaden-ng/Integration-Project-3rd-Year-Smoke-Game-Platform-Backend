package be.kdg.gameplatformbackend.friendship.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository {
    boolean existsBetween(PlayerId senderId, PlayerId receiverId);

    void addFriendship(Friendship friendship);

    Optional<Friendship> getFriendship(PlayerId senderPlayerId, PlayerId receiverPlayerId);

    void save(Friendship friendship);

    List<Friendship> getAllAcceptedFriendship(PlayerId playerId);

    void deleteFriendship(FriendshipId id);
}
