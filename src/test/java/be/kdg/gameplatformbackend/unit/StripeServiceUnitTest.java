package be.kdg.gameplatformbackend.unit;

import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.lobby.infrastructure.match.DbMatchRepository;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.exception.InvalidRequestException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.LineItemCollection;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionListLineItemsParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


class StripeServiceUnitTest {
    @InjectMocks
    private StripeService stripeService;
    @Mock
    private BasketService basketService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCalculateCorrectAmount_ForEachLineItem() {
        // Arrange
        var basketId = new BasketId(UUID.randomUUID());

        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(UUID.randomUUID(), "Game A", BigDecimal.valueOf(10.50)),
                new GamePurchaseItemRequest(UUID.randomUUID(), "Game B", BigDecimal.valueOf(5.25))
        );

        Session mockedSession = mock(Session.class);
        when(mockedSession.getId()).thenReturn("sess_789");
        when(mockedSession.getUrl()).thenReturn("https://checkout.stripe.com/session/sess_789");

        try (MockedStatic<Session> sessionStaticMock = mockStatic(Session.class)) {
            sessionStaticMock.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenReturn(mockedSession);

            // Act
            stripeService.createStripeSession(basketId, order);

            ArgumentCaptor<SessionCreateParams> captor = ArgumentCaptor.forClass(SessionCreateParams.class);
            sessionStaticMock.verify(() -> Session.create(captor.capture()));

            List<SessionCreateParams.LineItem> lineItems = captor.getValue().getLineItems();

            //Assert
            assertEquals(2, lineItems.size());

            assertEquals(1050L, lineItems.get(0).getPriceData().getUnitAmount());
            assertEquals(525L, lineItems.get(1).getPriceData().getUnitAmount());
        }
    }

    @Test
    void shouldIncludeCorrectProductData_InStripeSession() {
        // Arrange
        var basketId = new BasketId(UUID.randomUUID());

        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(UUID.randomUUID(), "Super Mario", BigDecimal.valueOf(20.0))
        );

        Session mockedSession = mock(Session.class);
        when(mockedSession.getId()).thenReturn("sess_101");
        when(mockedSession.getUrl()).thenReturn("https://checkout.stripe.com/session/sess_101");

        try (MockedStatic<Session> sessionStaticMock = mockStatic(Session.class)) {
            sessionStaticMock.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenReturn(mockedSession);

            // Act
            stripeService.createStripeSession(basketId, order);

            ArgumentCaptor<SessionCreateParams> captor = ArgumentCaptor.forClass(SessionCreateParams.class);
            sessionStaticMock.verify(() -> Session.create(captor.capture()));

            List<SessionCreateParams.LineItem> lineItems = captor.getValue().getLineItems();
            assertEquals(1, lineItems.size());

            SessionCreateParams.LineItem.PriceData.ProductData productData =
                    lineItems.get(0).getPriceData().getProductData();

            //Assert
            assertEquals("Super Mario", productData.getName());
        }
    }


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
        
        String[] screenshots = {};
        GameDto game = new GameDto(
                UUID.randomUUID(),
                "Test Game",
                "Description",
                "http://game-service",
                BigDecimal.valueOf(19.99),
                1,
                4,
                "",
                screenshots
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
        String[] screenshots = {};
        GameDto game = new GameDto(
                UUID.randomUUID(),
                "Test Game",
                "Description",
                "http://game-service",
                BigDecimal.valueOf(19.99),
                1,
                4,
                "",
                screenshots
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
    void shouldProcessCheckoutSessionCompletedEvent() throws Exception {
        // Arrange
        UUID basketId = UUID.randomUUID();
        String payload = "{}";
        String sig = "valid_signature";

        StripeService stripeService = new StripeService(basketService, "sk_test", "test_secret");

        Event mockEvent = Mockito.mock(Event.class);
        EventDataObjectDeserializer deserializer = Mockito.mock(EventDataObjectDeserializer.class);
        Session mockSession = Mockito.mock(Session.class);

        when(mockEvent.getType()).thenReturn("checkout.session.completed");
        when(mockEvent.getDataObjectDeserializer()).thenReturn(deserializer);
        when(deserializer.getObject()).thenReturn(Optional.of(mockSession));
        when(mockSession.getMetadata()).thenReturn(Map.of("basketId", basketId.toString()));

        try (MockedStatic<Webhook> webhookMock = Mockito.mockStatic(Webhook.class)) {
            webhookMock.when(() ->
                    Webhook.constructEvent(payload, sig, "test_secret") // must match exactly
            ).thenReturn(mockEvent);

            // Act
            stripeService.handleWebhook(payload, sig);

            // Assert
            ArgumentCaptor<BasketId> captor = ArgumentCaptor.forClass(BasketId.class);
            verify(basketService).checkout(captor.capture());
            assertEquals(basketId, captor.getValue().id());
        }
    }


    @Test
    void shouldFailWhenSessionCannotBeParsed() {
        // Arrange
        String payload = "{}";
        String sig = "valid_signature";
        StripeService stripeService = new StripeService(basketService, "sk_test", "test_secret");

        Event event = Mockito.mock(Event.class);
        EventDataObjectDeserializer deserializer = Mockito.mock(EventDataObjectDeserializer.class);

        Mockito.when(event.getType()).thenReturn("checkout.session.completed");
        Mockito.when(event.getDataObjectDeserializer()).thenReturn(deserializer);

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