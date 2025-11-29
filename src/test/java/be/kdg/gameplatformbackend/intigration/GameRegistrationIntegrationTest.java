package be.kdg.gameplatformbackend.intigration;

import be.kdg.gameplatformbackend.shared.infrastructure.messaging.events.GameRegisteredEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "classpath:sql/data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Testcontainers
class GameRegistrationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine");

    @Container
    static RabbitMQContainer rabbitMQ =
            new RabbitMQContainer("rabbitmq:4.0-management-alpine")
                    .withAdminPassword("guest");

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private WebTestClient webTestClient;

    @Autowired
    public void setWebTestClient(@LocalServerPort int port) {
        this.webTestClient = WebTestClient
                .bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.rabbitmq.host", rabbitMQ::getHost);
        registry.add("spring.rabbitmq.port", rabbitMQ::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbitMQ::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitMQ::getAdminPassword);
    }

    @Test
    void scenario1_whenGameRegistrationEventReceived_thenGameIsSavedInDatabase() {
        // Given
        UUID gameId = UUID.randomUUID();
        GameRegisteredEvent event = new GameRegisteredEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                gameId,
                "Tic-Tac-Toe",
                "Classic Tic-Tac-Toe game for two players",
                BigDecimal.ZERO,
                "http://localhost:8080",
                2,
                2
        );

        // When
        rabbitTemplate.convertAndSend(
                "game-platform-exchange",
                "game.registered",
                event
        );

        // Then
        await().untilAsserted(() -> webTestClient.get()
                .uri("/api/games")
                .exchange()
                .expectStatus().isOk());
    }

    @Test
    void scenario2_whenGameIsRegistered_thenPlayersCanSeeItInGameList() {
        UUID gameId = UUID.randomUUID();

        GameRegisteredEvent event = new GameRegisteredEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                gameId,
                "Tic-Tac-Toe",
                "Classic Tic-Tac-Toe game for two players",
                BigDecimal.ZERO,
                "http://localhost:8080",
                2,
                2
        );

        rabbitTemplate.convertAndSend(
                "game-platform-exchange",
                "game.registered",
                event
        );

        await().untilAsserted(() -> webTestClient.get()
                .uri("/api/games")
                .exchange()
                .expectStatus().isOk());

        // test player from data.sql ( later create one?)
        UUID playerId = UUID.fromString("11111111-1111-1111-1111-111111111112");

        // add game to player's library
        webTestClient.post()
                .uri("/api/players/{playerId}/library/games/{gameId}", playerId, gameId)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/api/lobbies")
                .header("X-Player-Id", playerId.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                           { "gameId": "%s" }
                           """.formatted(gameId))
                .exchange()
                .expectStatus().isCreated();
    }


}


