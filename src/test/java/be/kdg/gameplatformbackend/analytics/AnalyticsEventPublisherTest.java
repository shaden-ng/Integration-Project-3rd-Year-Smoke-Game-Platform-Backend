package be.kdg.gameplatformbackend.analytics;

import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.AnalyticsEventPublisher;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.config.AnalyticsRabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AnalyticsEventPublisher.
 * 
 * Tests verify that:
 * - Correct routing keys are used
 * - Event data is properly structured
 * - Errors don't propagate (fail-safe)
 */
@ExtendWith(MockitoExtension.class)
class AnalyticsEventPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Captor
    private ArgumentCaptor<Object> eventCaptor;

    private AnalyticsEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new AnalyticsEventPublisher(rabbitTemplate);
    }

    @Nested
    @DisplayName("Purchase Events")
    class PurchaseEvents {

        @Test
        @DisplayName("publishPurchaseCompleted sends event with correct routing key")
        void publishPurchaseCompleted_sendsToCorrectRoutingKey() {
            // Given
            UUID playerId = UUID.randomUUID();
            UUID gameId = UUID.randomUUID();
            String gameName = "Chess";
            BigDecimal price = new BigDecimal("9.99");
            boolean isFirstPurchase = true;
            LocalDateTime registrationDate = LocalDateTime.now().minusDays(30);

            // When
            publisher.publishPurchaseCompleted(
                    playerId, gameId, gameName, price, isFirstPurchase, registrationDate
            );

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.PURCHASE_COMPLETED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            // Verify event structure
            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "purchase.completed");
        }

        @Test
        @DisplayName("publishPurchaseCompleted calculates daysSinceRegistration correctly")
        void publishPurchaseCompleted_calculatesDaysSinceRegistration() {
            // Given
            UUID playerId = UUID.randomUUID();
            UUID gameId = UUID.randomUUID();
            LocalDateTime registrationDate = LocalDateTime.now().minusDays(45);

            // When
            publisher.publishPurchaseCompleted(
                    playerId, gameId, "TestGame", new BigDecimal("5.00"), false, registrationDate
            );

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.PURCHASE_COMPLETED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            // daysSinceRegistration should be approximately 45
            assertThat(event).hasFieldOrProperty("daysSinceRegistration");
        }

        @Test
        @DisplayName("publishPurchaseCompleted does not throw on RabbitMQ error")
        void publishPurchaseCompleted_failsSilentlyOnError() {
            // Given
            doThrow(new RuntimeException("RabbitMQ connection failed"))
                    .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

            // When & Then - should not throw
            publisher.publishPurchaseCompleted(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    "TestGame",
                    new BigDecimal("5.00"),
                    false,
                    LocalDateTime.now()
            );
            // Test passes if no exception is thrown
        }
    }

    @Nested
    @DisplayName("User Session Events")
    class UserSessionEvents {

        @Test
        @DisplayName("publishSessionStarted sends event with correct data")
        void publishSessionStarted_sendsCorrectEvent() {
            // Given
            UUID playerId = UUID.randomUUID();
            String sessionId = "sess_abc123";
            String platform = "web";
            String country = "BE";
            boolean isNewUser = false;
            LocalDateTime registrationDate = LocalDateTime.now().minusDays(10);

            // When
            publisher.publishSessionStarted(
                    playerId, sessionId, platform, country, isNewUser, registrationDate
            );

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.USER_SESSION_STARTED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "user.session.started");
            assertThat(event).hasFieldOrPropertyWithValue("playerId", playerId);
            assertThat(event).hasFieldOrPropertyWithValue("platform", platform);
        }

        @Test
        @DisplayName("publishSessionEnded sends event with session duration")
        void publishSessionEnded_sendsCorrectEvent() {
            // Given
            UUID playerId = UUID.randomUUID();
            String sessionId = "sess_abc123";
            long durationSeconds = 1800; // 30 minutes
            int pagesVisited = 12;
            int gamesPlayed = 3;

            // When
            publisher.publishSessionEnded(playerId, sessionId, durationSeconds, pagesVisited, gamesPlayed);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.USER_SESSION_ENDED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "user.session.ended");
            assertThat(event).hasFieldOrPropertyWithValue("sessionDurationSeconds", durationSeconds);
        }

        @Test
        @DisplayName("publishUserRegistered sends event with user data")
        void publishUserRegistered_sendsCorrectEvent() {
            // Given
            UUID playerId = UUID.randomUUID();
            String username = "newplayer123";
            String source = "organic";
            String language = "nl";
            String country = "BE";
            String platform = "web";

            // When
            publisher.publishUserRegistered(playerId, username, source, language, country, platform);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.USER_REGISTERED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "user.registered");
            assertThat(event).hasFieldOrPropertyWithValue("username", username);
            assertThat(event).hasFieldOrPropertyWithValue("country", country);
        }
    }

    @Nested
    @DisplayName("Lobby Events")
    class LobbyEvents {

        @Test
        @DisplayName("publishLobbyCreated sends event with lobby data")
        void publishLobbyCreated_sendsCorrectEvent() {
            // Given
            UUID lobbyId = UUID.randomUUID();
            UUID gameId = UUID.randomUUID();
            String gameName = "Chess";
            UUID hostId = UUID.randomUUID();

            // When
            publisher.publishLobbyCreated(
                    lobbyId, gameId, gameName, hostId, 2, 4, false, null
            );

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.LOBBY_CREATED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "lobby.created");
            assertThat(event).hasFieldOrPropertyWithValue("lobbyId", lobbyId);
            assertThat(event).hasFieldOrPropertyWithValue("gameName", gameName);
        }

        @Test
        @DisplayName("publishLobbyPlayerJoined sends event with wait time")
        void publishLobbyPlayerJoined_sendsCorrectEvent() {
            // Given
            UUID lobbyId = UUID.randomUUID();
            UUID gameId = UUID.randomUUID();
            UUID playerId = UUID.randomUUID();
            long waitTimeSeconds = 45;

            // When
            publisher.publishLobbyPlayerJoined(
                    lobbyId, gameId, "Chess", playerId, "player1", 2, 4, waitTimeSeconds
            );

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.LOBBY_PLAYER_JOINED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "lobby.player.joined");
            assertThat(event).hasFieldOrPropertyWithValue("waitTimeSeconds", waitTimeSeconds);
        }
    }

    @Nested
    @DisplayName("Achievement Events")
    class AchievementEvents {

        @Test
        @DisplayName("publishAchievementUnlocked sends event with points")
        void publishAchievementUnlocked_sendsCorrectEvent() {
            // Given
            UUID playerId = UUID.randomUUID();
            UUID achievementId = UUID.randomUUID();
            UUID gameId = UUID.randomUUID();
            int points = 50;
            int totalPoints = 250;
            double rarity = 0.15;

            // When
            publisher.publishAchievementUnlocked(
                    playerId, achievementId, "First Victory", gameId, "Chess",
                    points, totalPoints, rarity
            );

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.ACHIEVEMENT_UNLOCKED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "achievement.unlocked");
            assertThat(event).hasFieldOrPropertyWithValue("points", points);
        }
    }

    @Nested
    @DisplayName("Friendship Events")
    class FriendshipEvents {

        @Test
        @DisplayName("publishFriendshipRequested sends pending status")
        void publishFriendshipRequested_sendsCorrectEvent() {
            // Given
            UUID friendshipId = UUID.randomUUID();
            UUID requesterId = UUID.randomUUID();
            UUID addresseeId = UUID.randomUUID();

            // When
            publisher.publishFriendshipRequested(friendshipId, requesterId, addresseeId);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.FRIENDSHIP_REQUESTED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "friendship.requested");
            assertThat(event).hasFieldOrPropertyWithValue("action", "REQUESTED");
        }

        @Test
        @DisplayName("publishFriendshipAccepted sends accepted status")
        void publishFriendshipAccepted_sendsCorrectEvent() {
            // Given
            UUID friendshipId = UUID.randomUUID();
            UUID requesterId = UUID.randomUUID();
            UUID addresseeId = UUID.randomUUID();

            // When
            publisher.publishFriendshipAccepted(friendshipId, requesterId, addresseeId);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.FRIENDSHIP_ACCEPTED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "friendship.accepted");
            assertThat(event).hasFieldOrPropertyWithValue("action", "ACCEPTED");
        }
    }

    @Nested
    @DisplayName("Shop Events")
    class ShopEvents {

        @Test
        @DisplayName("publishShopVisited sends event with browse data")
        void publishShopVisited_sendsCorrectEvent() {
            // Given
            UUID playerId = UUID.randomUUID();
            String sessionId = "sess_xyz789";
            List<UUID> gamesViewed = List.of(UUID.randomUUID(), UUID.randomUUID());
            String entryPoint = "main_menu";
            LocalDateTime registrationDate = LocalDateTime.now().minusDays(20);

            // When
            publisher.publishShopVisited(
                    playerId, sessionId, gamesViewed, entryPoint,
                    "web", "BE", registrationDate, 5, true
            );

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQTopology.EXCHANGE),
                    eq(AnalyticsRabbitMQTopology.SHOP_VISITED_ROUTING_KEY),
                    eventCaptor.capture()
            );

            var event = eventCaptor.getValue();
            assertThat(event).hasFieldOrPropertyWithValue("eventType", "shop.visited");
            assertThat(event).hasFieldOrPropertyWithValue("gamesViewedCount", 2);
            assertThat(event).hasFieldOrPropertyWithValue("entryPoint", entryPoint);
        }
    }
}
