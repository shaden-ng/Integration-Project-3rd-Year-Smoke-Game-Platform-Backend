package be.kdg.gameplatformbackend.unit;
import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.Test;
import com.stripe.model.checkout.Session;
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

             // Verify dat Session.create is aangeroepen
             sessionStaticMock.verify(() -> Session.create(any(SessionCreateParams.class)));
         }
     }
    @Test
    void shouldCheckoutProductsSuccessfully_withBasketDTO() {
        // Arrange
        BasketService basketServiceMock = mock(BasketService.class);
        StripeService stripeService = new StripeService(basketServiceMock);

        var basketId = new BasketId(UUID.randomUUID());
        var playerId = new PlayerId(UUID.randomUUID());

        // Maak GameDto's aan
        var game1 = new GameDto(UUID.randomUUID(), "Game A", "Desc A", "urlA", BigDecimal.valueOf(10.0), 1, 4);
        var game2 = new GameDto(UUID.randomUUID(), "Game B", "Desc B", "urlB", BigDecimal.valueOf(15.0), 2, 6);
        Set<GameDto> games = Set.of(game1, game2);

        // Maak BasketDTO
        BasketDto basketDto = new BasketDto(basketId, playerId, games);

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



}
