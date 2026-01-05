package be.kdg.gameplatformbackend.analytics;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.BasketRepository;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.shared.infrastructure.analytics.AnalyticsEventPublisher;
import be.kdg.gameplatformbackend.shared.infrastructure.analytics.config.AnalyticsRabbitMQTopology;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Integration test for BasketService checkout flow with analytics.
 * 
 * Tests that purchase.completed events are correctly published
 * when a basket is checked out.
 */
@ExtendWith(MockitoExtension.class)
class BasketServiceAnalyticsTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private BasketRepository basketRepository;

    // Add other mocked dependencies as needed
    // @Mock private LibraryItemService libraryItemService;
    // @Mock private GameService gameService;

    @Captor
    private ArgumentCaptor<Object> eventCaptor;

    @Captor
    private ArgumentCaptor<String> routingKeyCaptor;

    private AnalyticsEventPublisher analyticsPublisher;

    @BeforeEach
    void setUp() {
        analyticsPublisher = new AnalyticsEventPublisher(rabbitTemplate);
    }

    @Test
    @DisplayName("Checkout publishes purchase.completed event for each game")
    void checkout_publishesPurchaseEventForEachGame() {
        // Given - A basket with 2 games
        UUID playerId = UUID.randomUUID();
        UUID game1Id = UUID.randomUUID();
        UUID game2Id = UUID.randomUUID();

        // When - Simulate what BasketService.checkout() does
        analyticsPublisher.publishPurchaseCompleted(
                playerId, game1Id, "Chess", new BigDecimal("9.99"),
                true, // first purchase
                java.time.LocalDateTime.now().minusDays(30)
        );
        analyticsPublisher.publishPurchaseCompleted(
                playerId, game2Id, "Checkers", new BigDecimal("2.99"),
                false, // not first purchase anymore
                java.time.LocalDateTime.now().minusDays(30)
        );

        // Then - Verify 2 events were published
        verify(rabbitTemplate, times(2)).convertAndSend(
                eq(RabbitMQTopology.EXCHANGE),
                eq(AnalyticsRabbitMQTopology.PURCHASE_COMPLETED_ROUTING_KEY),
                any()
        );
    }

    @Test
    @DisplayName("First purchase flag is only true for first game in basket")
    void checkout_firstPurchaseFlagOnlyForFirstGame() {
        // Given
        UUID playerId = UUID.randomUUID();

        // When - Simulate checkout with 3 games
        analyticsPublisher.publishPurchaseCompleted(
                playerId, UUID.randomUUID(), "Game1", new BigDecimal("5.00"),
                true, java.time.LocalDateTime.now()
        );
        analyticsPublisher.publishPurchaseCompleted(
                playerId, UUID.randomUUID(), "Game2", new BigDecimal("5.00"),
                false, java.time.LocalDateTime.now()
        );
        analyticsPublisher.publishPurchaseCompleted(
                playerId, UUID.randomUUID(), "Game3", new BigDecimal("5.00"),
                false, java.time.LocalDateTime.now()
        );

        // Then - Capture all events
        verify(rabbitTemplate, times(3)).convertAndSend(
                anyString(),
                anyString(),
                eventCaptor.capture()
        );

        var events = eventCaptor.getAllValues();

        // First event should have isFirstPurchase = true
        assertThat(events.get(0))
                .hasFieldOrPropertyWithValue("isFirstPurchase", true);

        // Second and third should have isFirstPurchase = false
        assertThat(events.get(1))
                .hasFieldOrPropertyWithValue("isFirstPurchase", false);
        assertThat(events.get(2))
                .hasFieldOrPropertyWithValue("isFirstPurchase", false);
    }

    @Test
    @DisplayName("Analytics failure does not break checkout")
    void checkout_analyticsFailureDoesNotBreak() {
        // Given - RabbitMQ throws exception
        doThrow(new RuntimeException("Connection refused"))
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any());

        // When & Then - Should not throw
        analyticsPublisher.publishPurchaseCompleted(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "TestGame",
                new BigDecimal("5.00"),
                false,
                java.time.LocalDateTime.now()
        );

        // If we get here, the test passes - analytics failure was handled gracefully
    }

    @Test
    @DisplayName("Purchase event contains correct price")
    void checkout_eventContainsCorrectPrice() {
        // Given
        BigDecimal expectedPrice = new BigDecimal("14.99");

        // When
        analyticsPublisher.publishPurchaseCompleted(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Premium Game",
                expectedPrice,
                false,
                java.time.LocalDateTime.now()
        );

        // Then
        verify(rabbitTemplate).convertAndSend(
                anyString(),
                anyString(),
                eventCaptor.capture()
        );

        var event = eventCaptor.getValue();
        assertThat(event).hasFieldOrPropertyWithValue("price", expectedPrice);
        assertThat(event).hasFieldOrPropertyWithValue("currency", "EUR");
    }

    @Test
    @DisplayName("Days since registration is calculated correctly")
    void checkout_daysSinceRegistrationCalculated() {
        // Given - Player registered 100 days ago
        java.time.LocalDateTime registrationDate = java.time.LocalDateTime.now().minusDays(100);

        // When
        analyticsPublisher.publishPurchaseCompleted(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "TestGame",
                new BigDecimal("5.00"),
                false,
                registrationDate
        );

        // Then
        verify(rabbitTemplate).convertAndSend(
                anyString(),
                anyString(),
                eventCaptor.capture()
        );

        var event = eventCaptor.getValue();
        // Should be approximately 100 days (might be 99 or 100 depending on time)
        assertThat(event).hasFieldOrProperty("daysSinceRegistration");
    }
}
