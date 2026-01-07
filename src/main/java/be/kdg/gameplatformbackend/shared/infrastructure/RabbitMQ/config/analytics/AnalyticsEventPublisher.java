package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics;

import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.config.AnalyticsRabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.analytics.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Central publisher for all analytics events.
 * 
 * This component is responsible for publishing analytics events to RabbitMQ,
 * where they will be consumed by Logstash and indexed into Elasticsearch.
 * 
 * Usage:
 * - Inject this component into services that need to publish analytics events
 * - Call the appropriate publish method when an analytics-relevant action occurs
 * - All events are published asynchronously to not block the main flow
 * 
 * Flow: Service → AnalyticsEventPublisher → RabbitMQ → Logstash → Elasticsearch → Kibana
 */
@Component
public class AnalyticsEventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(AnalyticsEventPublisher.class);
    
    private final RabbitTemplate rabbitTemplate;
    
    public AnalyticsEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    
    // =========================================================================
    // USER EVENTS
    // =========================================================================
    
    /**
     * Publish when a user starts a new session (login)
     */
    public void publishSessionStarted(
            UUID playerId,
            String sessionId,
            String platform,
            String ipCountry,
            boolean isNewUser,
            LocalDateTime registrationDate
    ) {
        try {
            var event = UserSessionStartedEvent.create(
                    playerId, sessionId, platform, ipCountry, isNewUser, registrationDate
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.USER_SESSION_STARTED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published session started event for player: {}", playerId);
            
        } catch (Exception e) {
            logger.error("Failed to publish session started event for player {}: {}", 
                    playerId, e.getMessage(), e);
        }
    }
    
    /**
     * Publish when a user ends their session (logout/timeout)
     */
    public void publishSessionEnded(
            UUID playerId,
            String sessionId,
            long sessionDurationSeconds,
            int pagesVisited,
            int gamesPlayed
    ) {
        try {
            var event = UserSessionEndedEvent.create(
                    playerId, sessionId, sessionDurationSeconds, pagesVisited, gamesPlayed
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.USER_SESSION_ENDED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published session ended event for player: {}", playerId);
            
        } catch (Exception e) {
            logger.error("Failed to publish session ended event for player {}: {}", 
                    playerId, e.getMessage(), e);
        }
    }
    
    /**
     * Publish when a new user registers
     */
    public void publishUserRegistered(
            UUID playerId,
            String username,
            String registrationSource,
            String language,
            String country,
            String platform
    ) {
        try {
            var event = UserRegisteredEvent.create(
                    playerId, username, registrationSource, language, country, platform
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.USER_REGISTERED_ROUTING_KEY,
                    event
            );
            
            logger.info("Published user registered event for player: {} ({})", playerId, username);
            
        } catch (Exception e) {
            logger.error("Failed to publish user registered event for player {}: {}", 
                    playerId, e.getMessage(), e);
        }
    }
    
    // =========================================================================
    // PURCHASE EVENTS
    // =========================================================================
    
    /**
     * Publish when a purchase is completed.
     * CRITICAL for Revenue & Monetization Dashboard!
     */
    public void publishPurchaseCompleted(
            UUID playerId,
            UUID gameId,
            String gameName,
            BigDecimal price,
            boolean isFirstPurchase,
            LocalDateTime registrationDate
    ) {
        try {
            var event = PurchaseCompletedEvent.create(
                    playerId, gameId, gameName, price, isFirstPurchase, registrationDate
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.PURCHASE_COMPLETED_ROUTING_KEY,
                    event
            );
            
            logger.info("Published purchase completed event: player={}, game={}, price={}", 
                    playerId, gameName, price);
            
        } catch (Exception e) {
            logger.error("Failed to publish purchase completed event for player {}: {}", 
                    playerId, e.getMessage(), e);
        }
    }
    
    /**
     * Publish when a user visits the shop page.
     * Important for funnel analysis (shop → purchase conversion)
     */
    public void publishShopVisited(
            UUID playerId,
            String sessionId,
            List<UUID> gamesViewed,
            String entryPoint,
            String platform,
            String country,
            LocalDateTime registrationDate,
            int previousShopVisits,
            boolean hasPurchasedBefore
    ) {
        try {
            var event = ShopVisitedEvent.create(
                    playerId, sessionId, gamesViewed, entryPoint, platform, country,
                    registrationDate, previousShopVisits, hasPurchasedBefore
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.SHOP_VISITED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published shop visited event for player: {}", playerId);
            
        } catch (Exception e) {
            logger.error("Failed to publish shop visited event for player {}: {}", 
                    playerId, e.getMessage(), e);
        }
    }
    
    // =========================================================================
    // LOBBY EVENTS
    // =========================================================================
    
    /**
     * Publish when a lobby is created
     */
    public void publishLobbyCreated(
            UUID lobbyId,
            UUID gameId,
            String gameName,
            UUID hostPlayerId,
            int minPlayers,
            int maxPlayers,
            boolean isPrivate,
            String inviteCode
    ) {
        try {
            var event = LobbyCreatedAnalyticsEvent.create(
                    lobbyId, gameId, gameName, hostPlayerId, minPlayers, maxPlayers, isPrivate, inviteCode
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.LOBBY_CREATED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published lobby created event: lobby={}, game={}", lobbyId, gameName);
            
        } catch (Exception e) {
            logger.error("Failed to publish lobby created event for lobby {}: {}", 
                    lobbyId, e.getMessage(), e);
        }
    }
    
    /**
     * Publish when a player joins a lobby
     */
    public void publishLobbyPlayerJoined(
            UUID lobbyId,
            UUID gameId,
            String gameName,
            UUID playerId,
            String displayName,
            int currentPlayerCount,
            int maxPlayers,
            long waitTimeSeconds
    ) {
        try {
            var event = LobbyPlayerJoinedEvent.create(
                    lobbyId, gameId, gameName, playerId, displayName, 
                    currentPlayerCount, maxPlayers, waitTimeSeconds
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.LOBBY_PLAYER_JOINED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published lobby player joined event: player={}, lobby={}", playerId, lobbyId);
            
        } catch (Exception e) {
            logger.error("Failed to publish lobby player joined event for player {}: {}", 
                    playerId, e.getMessage(), e);
        }
    }
    
    // =========================================================================
    // ACHIEVEMENT EVENTS
    // =========================================================================
    
    /**
     * Publish when a player unlocks an achievement
     */
    public void publishAchievementUnlocked(
            UUID playerId,
            UUID achievementId,
            String achievementName,
            UUID gameId,
            String gameName,
            int points,
            int totalPlayerPoints,
            double rarity
    ) {
        try {
            var event = AchievementUnlockedAnalyticsEvent.create(
                    playerId, achievementId, achievementName, gameId, gameName,
                    points, totalPlayerPoints, rarity
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.ACHIEVEMENT_UNLOCKED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published achievement unlocked event: player={}, achievement={}", 
                    playerId, achievementName);
            
        } catch (Exception e) {
            logger.error("Failed to publish achievement unlocked event for player {}: {}", 
                    playerId, e.getMessage(), e);
        }
    }
    
    // =========================================================================
    // FRIENDSHIP EVENTS
    // =========================================================================
    
    /**
     * Publish when a friend request is sent
     */
    public void publishFriendshipRequested(
            UUID friendshipId,
            UUID requesterId,
            UUID addresseeId
    ) {
        try {
            var event = FriendshipAnalyticsEvent.createRequested(friendshipId, requesterId, addresseeId);
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.FRIENDSHIP_REQUESTED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published friendship requested event: {} -> {}", requesterId, addresseeId);
            
        } catch (Exception e) {
            logger.error("Failed to publish friendship requested event: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Publish when a friend request is accepted
     */
    public void publishFriendshipAccepted(
            UUID friendshipId,
            UUID requesterId,
            UUID addresseeId
    ) {
        try {
            var event = FriendshipAnalyticsEvent.createAccepted(friendshipId, requesterId, addresseeId);
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.FRIENDSHIP_ACCEPTED_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published friendship accepted event: {} <-> {}", requesterId, addresseeId);
            
        } catch (Exception e) {
            logger.error("Failed to publish friendship accepted event: {}", e.getMessage(), e);
        }
    }
    
    // =========================================================================
    // GAME EVENTS
    // =========================================================================
    
    /**
     * Publish when a game is started
     */
    public void publishGameStarted(
            UUID gameId,
            String gameName,
            UUID lobbyId,
            UUID hostPlayerId,
            List<UUID> playerIds,
            int aiPlayerCount,
            String gameMode,
            LocalDateTime lobbyCreatedAt
    ) {
        try {
            var event = GameStartedEvent.create(
                    gameId, gameName, lobbyId, hostPlayerId, playerIds, 
                    aiPlayerCount, gameMode, lobbyCreatedAt
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.GAME_STARTED_ANALYTICS_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published game started event: game={}, lobby={}, players={}", 
                    gameId, lobbyId, playerIds.size());
            
        } catch (Exception e) {
            logger.error("Failed to publish game started event for game {}: {}", 
                    gameId, e.getMessage(), e);
        }
    }
    
    /**
     * Publish when a game is finished
     */
    public void publishGameFinished(
            UUID gameId,
            String gameName,
            UUID lobbyId,
            UUID matchId,
            List<UUID> playerIds,
            long gameDurationSeconds,
            String completionReason,
            UUID winnerId,
            List<String> playerScores,
            boolean wasAbandoned,
            LocalDateTime gameStartedAt
    ) {
        try {
            var event = GameFinishedEvent.create(
                    gameId, gameName, lobbyId, matchId, playerIds, 
                    gameDurationSeconds, completionReason, winnerId, 
                    playerScores, wasAbandoned, gameStartedAt
            );
            
            rabbitTemplate.convertAndSend(
                    RabbitMQTopology.EXCHANGE,
                    AnalyticsRabbitMQTopology.GAME_FINISHED_ANALYTICS_ROUTING_KEY,
                    event
            );
            
            logger.debug("Published game finished event: game={}, duration={}s, reason={}", 
                    gameId, gameDurationSeconds, completionReason);
            
        } catch (Exception e) {
            logger.error("Failed to publish game finished event for game {}: {}", 
                    gameId, e.getMessage(), e);
        }
    }
}
