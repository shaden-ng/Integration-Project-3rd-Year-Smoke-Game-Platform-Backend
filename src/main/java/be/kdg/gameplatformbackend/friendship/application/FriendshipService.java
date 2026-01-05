package be.kdg.gameplatformbackend.friendship.application;

import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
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
    private final PlayerApi playerApi;

    public FriendshipService(FriendshipRepository dbFriendshipRepository, PlayerApi playerApi) {
        this.dbFriendshipRepository = dbFriendshipRepository;
        this.playerApi = playerApi;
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

    public List<PlayerInfo> getFriends(UUID id) {
        PlayerId playerId = new PlayerId(id);

//        return dbFriendshipRepository.getAllAcceptedFriendship(playerId).stream()
//                .map(f -> {
//                    UUID friendId = f.getSender().equals(playerId)
//                            ? f.getReceiver().id()
//                            : f.getSender().id();
//                    return playerApi.getPlayerInfo(new PlayerId(friendId)); // call API for each friend
//                })
//                .toList();

        List<UUID> friendIds = dbFriendshipRepository.getAllAcceptedFriendship(playerId).stream()
                .map(f -> f.getSender().equals(playerId)
                        ? f.getReceiver().id()
                        : f.getSender().id())
                .toList();

        List<PlayerId> playerIds = friendIds.stream().map(PlayerId::new).toList();
        return playerApi.getPlayersInfo(playerIds);

    }

    public void rejectFriendRequest(UUID playerId, UUID senderId) {
        if (playerId.equals(senderId)) throw new FriendRequestException("Only receiver can reject friend request");
        Friendship friendship = getFriendship(senderId,playerId);
        dbFriendshipRepository.deleteFriendship(friendship.getId());
    }
}
