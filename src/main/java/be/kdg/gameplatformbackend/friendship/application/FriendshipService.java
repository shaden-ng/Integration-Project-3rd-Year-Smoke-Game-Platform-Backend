package be.kdg.gameplatformbackend.friendship.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipId;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipRepository;
import be.kdg.gameplatformbackend.friendship.domain.exception.FriendRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class FriendshipService {
    private final FriendshipRepository dbFriendshipRepository;

    public FriendshipService(FriendshipRepository dbFriendshipRepository) {
        this.dbFriendshipRepository = dbFriendshipRepository;
    }

    public Friendship addFriend(UUID senderId, UUID receiverId) {
        PlayerId senderPlayerId = new PlayerId(senderId);
        PlayerId receiverPlayerId = new PlayerId(receiverId);

        if (dbFriendshipRepository.existsBetween(senderPlayerId, receiverPlayerId)) {
            throw new FriendRequestException("Already pending requests");
        }

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                senderPlayerId,
                receiverPlayerId
        );
        dbFriendshipRepository.addFriendship(friendship);
        return friendship;
    }

    public Friendship getFriendship(UUID senderId, UUID senderId1) {
        PlayerId senderPlayerId = new PlayerId(senderId);
        PlayerId receiverPlayerId = new PlayerId(senderId1);
        return dbFriendshipRepository.getFriendship(senderPlayerId, receiverPlayerId);
    }
}
