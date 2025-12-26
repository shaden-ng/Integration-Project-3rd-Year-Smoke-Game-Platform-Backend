package be.kdg.gameplatformbackend.friendship.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendshipRepository {
    boolean existsBetween(PlayerId senderId, PlayerId receiverId);

    void addFriendship(Friendship friendship);

    Friendship getFriendship(PlayerId senderPlayerId, PlayerId receiverPlayerId);
}
