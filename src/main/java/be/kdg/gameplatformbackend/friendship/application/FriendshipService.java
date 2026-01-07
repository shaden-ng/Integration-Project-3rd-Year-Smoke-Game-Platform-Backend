package be.kdg.gameplatformbackend.friendship.application;

import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipId;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipRepository;
import be.kdg.gameplatformbackend.friendship.domain.exception.FriendRequestException;
import be.kdg.gameplatformbackend.notification.application.NotificationService;
import be.kdg.gameplatformbackend.notification.domain.NotificationType;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.AnalyticsEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class FriendshipService {
    private final FriendshipRepository dbFriendshipRepository;
    private final PlayerApi playerApi;
    private final NotificationService notificationService;
    private final AnalyticsEventPublisher analyticsEventPublisher;
    private static final Logger logger = LoggerFactory.getLogger(FriendshipService.class);

    public FriendshipService(FriendshipRepository dbFriendshipRepository, PlayerApi playerApi, NotificationService notificationService) {

    public FriendshipService(FriendshipRepository dbFriendshipRepository, AnalyticsEventPublisher analyticsEventPublisher) {
        this.dbFriendshipRepository = dbFriendshipRepository;
        this.playerApi = playerApi;
        this.notificationService = notificationService;
        this.analyticsEventPublisher = analyticsEventPublisher;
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
        notificationService.createNotification(receiverId, "New Friend Request", "Someone sent you a friend request", NotificationType.FRIEND_REQUEST_SENT, senderId);

        // Analytics: publish friendship requested event
        try {
            analyticsEventPublisher.publishFriendshipRequested(
                friendship.getId().id(),
                senderPlayerId.id(),
                receiverPlayerId.id()
            );
        } catch (Exception e) {
            logger.warn("Analytics failed: {}", e.getMessage());
        }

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
        notificationService.createNotification(senderId, "Accepted Friend Request", "You have a new friend! Play together now!", NotificationType.FRIEND_REQUEST_ACCEPTED, senderId);

        // Analytics: publish friendship accepted event
        try {
            analyticsEventPublisher.publishFriendshipAccepted(
                friendship.getId().id(),
                friendship.getSender().id(),
                friendship.getReceiver().id()
            );
        } catch (Exception e) {
            logger.warn("Analytics failed: {}", e.getMessage());
        }

        return friendship;
    }

    public List<PlayerInfo> getFriends(UUID id) {
        PlayerId playerId = new PlayerId(id);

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
