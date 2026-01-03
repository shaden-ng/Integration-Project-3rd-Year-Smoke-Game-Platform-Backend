package be.kdg.gameplatformbackend.friendship.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipId;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipRepository;
import be.kdg.gameplatformbackend.friendship.domain.exception.FriendRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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
            throw new FriendRequestException("Already have pending request");
        }

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                senderPlayerId,
                receiverPlayerId
        );
        dbFriendshipRepository.addFriendship(friendship);
        return friendship;
    }

    public Friendship getFriendship(UUID senderId, UUID receiverId) {
        PlayerId senderPlayerId = new PlayerId(senderId);
        PlayerId receiverPlayerId = new PlayerId(receiverId);
        return dbFriendshipRepository.getFriendship(senderPlayerId, receiverPlayerId).orElseThrow(() -> new FriendRequestException("Friend request not found between " + senderId + " and " + receiverId));
    }

    public Friendship acceptFriendRequest(UUID playerId, UUID senderId) {

        if (playerId.equals(senderId)) throw new FriendRequestException("Only receiver can accept friend request");

        Friendship friendship = getFriendship(senderId,playerId);

        friendship.accept(friendship.getSender());
        dbFriendshipRepository.save(friendship);
        return friendship;
    }

    public List<UUID> getFriends(UUID id) {
        PlayerId playerId = new PlayerId(id);
        List<Friendship> friendships = dbFriendshipRepository.getAllAcceptedFriendship(playerId);

        return friendships.stream()
                .map(f -> f.getSender().equals(playerId)
                        ? f.getReceiver().id()
                        : f.getSender().id())
                .toList();
    }

    public void rejectFriendRequest(UUID playerId, UUID senderId) {
        if (playerId.equals(senderId)) throw new FriendRequestException("Only receiver can reject friend request");
        Friendship friendship = getFriendship(senderId,playerId);
        dbFriendshipRepository.deleteFriendship(friendship.getId());
    }
}
