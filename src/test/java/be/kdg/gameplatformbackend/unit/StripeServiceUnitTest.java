package be.kdg.gameplatformbackend.unit;
import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.StripeResponse;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.Test;
import com.stripe.model.checkout.Session;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StripeServiceUnitTest {
     @Test
     void shouldCreateStripeSessionMocked() {
         // Arrange
         BasketService basketServiceMock = mock(BasketService.class);
         StripeService stripeService = new StripeService(basketServiceMock);

         var basketId = new BasketId(UUID.randomUUID());
         List<GamePurchaseItemRequest> order = List.of(
                 new GamePurchaseItemRequest(UUID.randomUUID(), "Test Game", BigDecimal.valueOf(19.99))
         );

         // Mock de Stripe Session
         Session mockedSession = mock(Session.class);
         when(mockedSession.getId()).thenReturn("sess_123");
         when(mockedSession.getUrl()).thenReturn("https://checkout.stripe.com/session/sess_123");

         try (MockedStatic<Session> sessionStaticMock = mockStatic(Session.class)) {
             sessionStaticMock.when(() -> Session.create(any(SessionCreateParams.class)))
                     .thenReturn(mockedSession);

             // Act
             StripeResponse response = stripeService.createStripeSession(basketId, order);

             // Assert
             assertNotNull(response);
             assertEquals("SUCCESS", response.getStatus());
             assertEquals("sess_123", response.getSessionId());
             assertEquals("https://checkout.stripe.com/session/sess_123", response.getSessionUrl());

             sessionStaticMock.verify(() -> Session.create(any(SessionCreateParams.class)));
         }
     }
    @Test
    void shouldCheckoutProductsSuccessfully_withBasketDto() {
        // Arrange
        BasketService basketServiceMock = mock(BasketService.class);
        StripeService stripeService = new StripeService(basketServiceMock);

        var basketId = new BasketId(UUID.randomUUID());
        var playerId = new PlayerId(UUID.randomUUID());

        // Maak GameDto's aan
        var game1 = new GameDto(UUID.randomUUID(), "Game A", "Desc A", "urlA", BigDecimal.valueOf(10.0), 1, 4, "https://example.com/gameA.jpg", new String[]{"https://example.com/gameA-screen1.jpg"});
        var game2 = new GameDto(UUID.randomUUID(), "Game B", "Desc B", "urlB", BigDecimal.valueOf(15.0), 2, 6, "https://example.com/gameB.jpg", new String[]{"https://example.com/gameB-screen1.jpg"});
        Set<GameDto> games = Set.of(game1, game2);

        // Maak BasketDTO
        BasketDto basketDto = new BasketDto(basketId.id(), playerId.id(), games);

        // Mock de service
        when(basketServiceMock.getBasketById(basketId)).thenReturn(basketDto);

        // Frontend purchase request
        List<GamePurchaseItemRequest> items = List.of(
                new GamePurchaseItemRequest(game1.id(), game1.name(), game1.price()),
                new GamePurchaseItemRequest(game2.id(), game2.name(), game2.price())
        );
        var purchaseRequest = new GamePurchaseRequest(playerId.id(), items, LocalDateTime.now());

        // Mock Stripe session
        Session mockedSession = mock(Session.class);
        when(mockedSession.getId()).thenReturn("sess_456");
        when(mockedSession.getUrl()).thenReturn("https://checkout.stripe.com/session/sess_456");

        try (MockedStatic<Session> sessionStaticMock = mockStatic(Session.class)) {
            sessionStaticMock.when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenReturn(mockedSession);

            // Act
            StripeResponse response = stripeService.checkoutProducts(basketId, purchaseRequest);

            // Assert
            assertNotNull(response);
            assertEquals("SUCCESS", response.getStatus());
            assertEquals("sess_456", response.getSessionId());

            sessionStaticMock.verify(() -> Session.create(any(SessionCreateParams.class)));
        }
    }

    @Test
    void shouldCalculateCorrectAmount_ForEachLineItem() {
        // Arrange
        BasketService basketServiceMock = mock(BasketService.class);
        StripeService stripeService = new StripeService(basketServiceMock);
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
        BasketService basketServiceMock = mock(BasketService.class);
        StripeService stripeService = new StripeService(basketServiceMock);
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
    void checkoutProducts_shouldThrowBusinessRuleViolation_whenBasketMismatch() {
        // Arrange
        BasketService basketServiceMock = mock(BasketService.class);
        StripeService stripeService = new StripeService(basketServiceMock);

        BasketId basketId = new BasketId(UUID.randomUUID());
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        // Backend basket met 1 game
        GameDto game = new GameDto(UUID.randomUUID(), "Game A", "Desc", "url", BigDecimal.valueOf(10.0), 1, 4, "https://example.com/gameA.jpg", new String[]{"https://example.com/gameA-screen1.jpg"});
        BasketDto basketDto = new BasketDto(basketId.id(), playerId.id(), Set.of(game));

        when(basketServiceMock.getBasketById(basketId)).thenReturn(basketDto);

        //  verkeerde prijs
        List<GamePurchaseItemRequest> items = List.of(
                new GamePurchaseItemRequest(game.id(), game.name(), BigDecimal.valueOf(1))
        );
        GamePurchaseRequest purchaseRequest = new GamePurchaseRequest(playerId.id(), items, LocalDateTime.now());

        // Act & Assert
        assertThrows(BusinessRuleViolation.class, () -> stripeService.checkoutProducts(basketId, purchaseRequest));
    }

    @Test
    void handleWebhook_shouldThrowRuntimeException_whenInvalidSignature() {
        // Arrange
        BasketService basketServiceMock = mock(BasketService.class);
        StripeService stripeService = new StripeService(basketServiceMock);

        try (MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class)) {
            webhookMock.when(() ->
                    Webhook.constructEvent(anyString(), anyString(), anyString())
            ).thenThrow(SignatureVerificationException.class);

            // Act & Assert
            assertThrows(RuntimeException.class, () -> stripeService.handleWebhook("payload", "sigHeader"));
        }
    }
}
