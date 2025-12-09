package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.StripeResponse;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.LineItemCollection;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionListLineItemsParams;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.stripe.model.checkout.Session;
import com.stripe.exception.InvalidRequestException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {StripeService.class})
@ActiveProfiles("test")
class StripeServiceIntegrationTest {
    @Autowired
    private StripeService stripeService;
    @MockitoBean
    private BasketService basketService;

    @Test
    void shouldCreatePaymentSession_WithValidPurchaseRequest() {
        var basketId = new BasketId(UUID.randomUUID());
        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(
                        UUID.randomUUID(),
                        "Test Game",
                        BigDecimal.valueOf(19.99))
        );

        // mock static method Session.create() zodat er geen echte API call gebeurt
        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {
            Session mockSession = Mockito.mock(Session.class);
            Mockito.when(mockSession.getId()).thenReturn("sess_123456");
            Mockito.when(mockSession.getUrl()).thenReturn("https://checkout.stripe.com/pay/sess_123456");

            mockedSession.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenReturn(mockSession);

            // Act
            StripeResponse response = stripeService.createStripeSession(basketId, order);

            // Assert
            assertEquals("SUCCESS", response.getStatus());
            assertNotNull(response.getSessionId());
            assertEquals("sess_123456", response.getSessionId());
            assertNotNull(response.getSessionUrl());
            assertTrue(response.getSessionUrl().contains("checkout"));
        }
    }


    @Test
    void shouldFail_WhenStripeApiThrowsException() throws Exception {
        var basketId = new BasketId(UUID.randomUUID());
        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(
                        UUID.randomUUID(),
                        "Test Game",
                        BigDecimal.valueOf(19.99))
        );

        // mockk static methode om een exception te gooien
        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {
            mockedSession.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenThrow(new InvalidRequestException(
                            "Bad request", null, null, "Bad Request", 400, null));

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> stripeService.createStripeSession(basketId, order));

            assertNotNull(exception.getCause());
            assertTrue(exception.getMessage().contains("Stripe session creation failed"));
            assertTrue(exception.getCause() instanceof InvalidRequestException);
        }
    }

    @Test
    void shouldCreateSession_WhenRequestMatchesBasket() {
        var basketId = new BasketId(UUID.randomUUID());
        UUID playerId = UUID.randomUUID();

        // Backend basket games
        GameDto game = new GameDto(
                UUID.randomUUID(),
                "Test Game",
                "Description",
                "http://game-service",
                BigDecimal.valueOf(19.99),
                1,
                4,
                "https://example.com/testgame.jpg",
                new String[]{"https://example.com/testgame-screen1.jpg"}
        );
        Set<GameDto> basketGames = Set.of(game);
        BasketDto basketDto = new BasketDto(basketId.id(), playerId, basketGames);
        Mockito.when(basketService.getBasketById(basketId))
                .thenReturn(basketDto);

        List<GamePurchaseItemRequest> itemRequests = basketGames.stream()
                .map(o -> new GamePurchaseItemRequest(o.id(), o.name(), o.price()))
                .collect(Collectors.toList());

        var purchaseRequest = new GamePurchaseRequest(playerId, itemRequests, LocalDateTime.now());

        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {
            Session mockSession = Mockito.mock(Session.class);
            Mockito.when(mockSession.getId()).thenReturn("sess_123456");
            Mockito.when(mockSession.getUrl()).thenReturn("https://checkout.stripe.com/pay/sess_123456");

            mockedSession.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenReturn(mockSession);

            // Act
            StripeResponse response = stripeService.checkoutProducts(basketId, purchaseRequest);

            // Assert
            assertNotNull(response);
            assertEquals("SUCCESS", response.getStatus());
            assertEquals("sess_123456", response.getSessionId());
            assertNotNull(response.getSessionUrl());
            assertTrue(response.getSessionUrl().contains("checkout"));
        }

    }

    @Test
    void shouldFail_WhenRequestDoesNotMatchBasket() {
        //Arrange
        var basketId = new BasketId(UUID.randomUUID());
        UUID playerId = UUID.randomUUID();

        GameDto game = new GameDto(
                UUID.randomUUID(),
                "Test Game",
                "Description",
                "http://game-service",
                BigDecimal.valueOf(19.99),
                1,
                4,
                "https://example.com/testgame.jpg",
                new String[]{"https://example.com/testgame-screen1.jpg"}
        );
        Set<GameDto> basketGames = Set.of(game);
        BasketDto basketDto = new BasketDto(basketId.id(), playerId, basketGames);

        Mockito.when(basketService.getBasketById(basketId))
                .thenReturn(basketDto);

        // Act
        List<GamePurchaseItemRequest> itemRequests = basketGames.stream()
                .map(o -> new GamePurchaseItemRequest(o.id(), "My Free Game", BigDecimal.ZERO))
                .collect(Collectors.toList());

        var purchaseRequest = new GamePurchaseRequest(playerId, itemRequests, LocalDateTime.now());

        //Assert
        BusinessRuleViolation exception = assertThrows(BusinessRuleViolation.class,
                () -> stripeService.checkoutProducts(basketId, purchaseRequest));

        assertEquals("Frontend basket items do not match backend basket!", exception.getMessage());
    }

    @Test
    void shouldThrowException_WhenSignatureInvalid() {
        String payload = "{}";
        String invalidSig = "invalid_signature";

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> stripeService.handleWebhook(payload, invalidSig));

        assertTrue(exception.getMessage().contains("Invalid Stripe webhook signature"));
    }

    @Test
    void shouldProcessCheckoutSessionCompletedEvent() throws Exception {
        //Arrange
        UUID basketId = UUID.randomUUID();
        String payload = "{}";
        String sig = "valid_signature";

        //mock stripe objecten
        Event event = Mockito.mock(Event.class);
        EventDataObjectDeserializer deserializer = Mockito.mock(EventDataObjectDeserializer.class);
        Session session = Mockito.mock(Session.class);


        Mockito.when(event.getType()).thenReturn("checkout.session.completed");
        Mockito.when(event.getDataObjectDeserializer()).thenReturn(deserializer);
        Mockito.when(deserializer.getObject()).thenReturn(Optional.of(session));
        Mockito.when(session.getMetadata()).thenReturn(Map.of("basketId", basketId.toString()));
        Mockito.when(session.listLineItems(Mockito.any(SessionListLineItemsParams.class)))
                .thenReturn(Mockito.mock(LineItemCollection.class));

        try (MockedStatic<Webhook> mockedWebhook = Mockito.mockStatic(Webhook.class)) {
            mockedWebhook.when(() -> Webhook.constructEvent(payload, sig, "test_secret"))
                    .thenReturn(event);

            //Act
            stripeService.handleWebhook(payload, sig);

            //Assert
            Mockito.verify(basketService).checkout(new BasketId(basketId));
        }
    }

    @Test
    void shouldExtractBasketIdFromMetadata() throws Exception {
        // Arrange
        UUID basketId = UUID.randomUUID();
        String payload = "{}";
        String sig = "valid_signature";

        Event event = Mockito.mock(Event.class);
        EventDataObjectDeserializer deserializer = Mockito.mock(EventDataObjectDeserializer.class);
        Session session = Mockito.mock(Session.class);

        Mockito.when(event.getType()).thenReturn("checkout.session.completed");
        Mockito.when(event.getDataObjectDeserializer()).thenReturn(deserializer);
        Mockito.when(deserializer.getObject()).thenReturn(Optional.of(session));
        Mockito.when(session.getMetadata()).thenReturn(Map.of("basketId", basketId.toString()));
        Mockito.when(session.listLineItems(Mockito.any(SessionListLineItemsParams.class)))
                .thenReturn(Mockito.mock(LineItemCollection.class));

        try (MockedStatic<Webhook> mockedWebhook = Mockito.mockStatic(Webhook.class)) {
            mockedWebhook.when(() -> Webhook.constructEvent(payload, sig, "test_secret"))
                    .thenReturn(event);

            // Act
            stripeService.handleWebhook(payload, sig);

            // Assert
            Mockito.verify(basketService).checkout(new BasketId(basketId));
        }
    }

    @Test
    void shouldFailWhenSessionCannotBeParsed() {
        // Arrange
        String payload = "{}";
        String sig = "valid_signature";

        Event event = Mockito.mock(Event.class);
        EventDataObjectDeserializer deserializer = Mockito.mock(EventDataObjectDeserializer.class);

        Mockito.when(event.getType()).thenReturn("checkout.session.completed");
        Mockito.when(event.getDataObjectDeserializer()).thenReturn(deserializer);

            // simuleer dat deserializer object niet kan geven
        Mockito.when(deserializer.getObject()).thenReturn(Optional.empty());
        Mockito.when(deserializer.getRawJson()).thenReturn("{invalid json}");

        //Act - Assert
        try (MockedStatic<Webhook> mockedWebhook = Mockito.mockStatic(Webhook.class)) {
            mockedWebhook.when(() -> Webhook.constructEvent(payload, sig, "test_secret"))
                    .thenReturn(event);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> stripeService.handleWebhook(payload, sig));

            assertTrue(exception.getMessage().contains("Unable to parse session from raw JSON"));
        }
    }
}