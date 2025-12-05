package be.kdg.gameplatformbackend.unit;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.Test;
import com.stripe.model.checkout.Session;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.util.List;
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

     //test
 }
