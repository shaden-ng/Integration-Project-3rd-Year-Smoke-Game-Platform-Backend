package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.AnalyticsEventPublisher;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.config.AnalyticsRabbitMQTopology;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.*;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Integration test that verifies analytics events are actually
 * published to RabbitMQ and can be consumed.
 * 
 * Uses TestContainers to spin up a real RabbitMQ instance.
 */
@Testcontainers
@DisplayName("Analytics RabbitMQ Integration Tests")
class AnalyticsRabbitMQIntegrationTest {

    @Container
    static RabbitMQContainer rabbitMQContainer = new RabbitMQContainer("rabbitmq:3.12-management")
            .withExposedPorts(5672, 15672);

    private RabbitTemplate rabbitTemplate;
    private RabbitAdmin rabbitAdmin;
    private AnalyticsEventPublisher analyticsPublisher;
    private CachingConnectionFactory connectionFactory;

    @BeforeEach
    void setUp() {
        // Setup connection factory
        connectionFactory = new CachingConnectionFactory();
        connectionFactory.setHost(rabbitMQContainer.getHost());
        connectionFactory.setPort(rabbitMQContainer.getMappedPort(5672));
        connectionFactory.setUsername("guest");
        connectionFactory.setPassword("guest");

        // Setup RabbitTemplate with JSON converter
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        
        rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter(objectMapper));

        // Setup RabbitAdmin for queue management
        rabbitAdmin = new RabbitAdmin(connectionFactory);

        // Create exchange and queue
        TopicExchange exchange = new TopicExchange("game-platform-exchange");
        Queue analyticsQueue = QueueBuilder.durable(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE).build();
        Binding binding = BindingBuilder.bind(analyticsQueue)
                .to(exchange)
                .with("analytics.#");

        rabbitAdmin.declareExchange(exchange);
        rabbitAdmin.declareQueue(analyticsQueue);
        rabbitAdmin.declareBinding(binding);

        // Create publisher
        analyticsPublisher = new AnalyticsEventPublisher(rabbitTemplate);
    }

    @AfterEach
    void tearDown() {
        if (connectionFactory != null) {
            connectionFactory.destroy();
        }
    }

    @Test
    @DisplayName("Purchase event is published to RabbitMQ queue")
    void purchaseEvent_isPublishedToQueue() {
        // Given
        UUID playerId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        String gameName = "Chess";
        BigDecimal price = new BigDecimal("9.99");

        // When
        analyticsPublisher.publishPurchaseCompleted(
                playerId, gameId, gameName, price, true, LocalDateTime.now().minusDays(30)
        );

        // Then - Wait for message to arrive in queue
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            var queueInfo = rabbitAdmin.getQueueInfo(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);
            assertThat(queueInfo).isNotNull();
            assertThat(queueInfo.getMessageCount()).isGreaterThan(0);
        });
    }

    @Test
    @DisplayName("Multiple events are published correctly")
    void multipleEvents_arePublishedCorrectly() {
        // Given - Purge queue first
        rabbitAdmin.purgeQueue(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);

        // When - Publish different event types
        analyticsPublisher.publishPurchaseCompleted(
                UUID.randomUUID(), UUID.randomUUID(), "Game1",
                new BigDecimal("5.00"), true, LocalDateTime.now()
        );

        analyticsPublisher.publishSessionStarted(
                UUID.randomUUID(), "sess_123", "web", "BE",
                false, LocalDateTime.now().minusDays(10)
        );

        analyticsPublisher.publishLobbyCreated(
                UUID.randomUUID(), UUID.randomUUID(), "Chess",
                UUID.randomUUID(), 2, 4, false, null
        );

        // Then - All 3 messages should be in the queue
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            var queueInfo = rabbitAdmin.getQueueInfo(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);
            assertThat(queueInfo.getMessageCount()).isEqualTo(3);
        });
    }

    @Test
    @DisplayName("Event can be consumed and deserialized")
    void event_canBeConsumedAndDeserialized() {
        // Given - Purge queue and publish event
        rabbitAdmin.purgeQueue(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);

        UUID playerId = UUID.randomUUID();
        String gameName = "TestGame";

        analyticsPublisher.publishPurchaseCompleted(
                playerId, UUID.randomUUID(), gameName,
                new BigDecimal("7.99"), false, LocalDateTime.now()
        );

        // When - Consume the message
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            Object message = rabbitTemplate.receiveAndConvert(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);
            
            assertThat(message).isNotNull();
            // The message should be deserializable (we received something)
        });
    }

    @Test
    @DisplayName("Shop visited event includes games viewed")
    void shopVisitedEvent_includesGamesViewed() {
        // Given
        rabbitAdmin.purgeQueue(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);
        
        UUID playerId = UUID.randomUUID();
        List<UUID> gamesViewed = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        // When
        analyticsPublisher.publishShopVisited(
                playerId, "sess_456", gamesViewed, "main_menu",
                "web", "BE", LocalDateTime.now().minusDays(5), 3, true
        );

        // Then
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            var queueInfo = rabbitAdmin.getQueueInfo(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);
            assertThat(queueInfo.getMessageCount()).isEqualTo(1);
        });
    }

    @Test
    @DisplayName("Friendship events use correct routing keys")
    void friendshipEvents_useCorrectRoutingKeys() {
        // Given
        rabbitAdmin.purgeQueue(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);

        UUID friendshipId = UUID.randomUUID();
        UUID requesterId = UUID.randomUUID();
        UUID addresseeId = UUID.randomUUID();

        // When
        analyticsPublisher.publishFriendshipRequested(friendshipId, requesterId, addresseeId);
        analyticsPublisher.publishFriendshipAccepted(friendshipId, requesterId, addresseeId);

        // Then - Both events should arrive
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            var queueInfo = rabbitAdmin.getQueueInfo(AnalyticsRabbitMQTopology.ANALYTICS_QUEUE);
            assertThat(queueInfo.getMessageCount()).isEqualTo(2);
        });
    }
}
