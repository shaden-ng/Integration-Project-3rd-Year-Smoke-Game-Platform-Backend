package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cglib.core.Local;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.stripe.model.checkout.Session;
import com.stripe.exception.InvalidRequestException;

import static org.mockito.ArgumentMatchers.any;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {StripeService.class})
class StripeServiceIntegrationTest {
    @Autowired
    private StripeService stripeService;
    @MockitoBean
    private BasketService basketService;
    private static final Logger logger = LoggerFactory.getLogger(StripeService.class);

    @Test
    void shouldCreatePaymentSession() {
        var basketId = new BasketId(UUID.randomUUID());
        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(
                        UUID.randomUUID(),
                        "Test Game",
                        BigDecimal.valueOf(19.99))
        );

        StripeResponse response = stripeService.createStripeSession(basketId, order);

        logger.info("Stripe session: " + response.getSessionUrl());

        assertEquals("SUCCESS", response.getStatus());
        assertNotNull(response.getSessionId(), "Session ID should not be null");
        assertTrue(response.getSessionId().length() > 5);
        assertNotNull(response.getSessionUrl(), "Session URL should not be null");
        assertTrue(response.getSessionUrl().contains("checkout"), "Response URL should be stripe checkout");

    }


    @Test
    void shouldFailWhenStripeApiThrowsException() throws Exception {

        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {

            // session create = statische methode in stripe API
            // mocken met MockedStatic
            mockedSession
                    .when(() -> Session.create(any(SessionCreateParams.class)))
                    .thenThrow(new InvalidRequestException("Bad request", null, null, "Bad Request", 400, null));

            // Arrange
            var basketId = new BasketId(UUID.randomUUID());
            List<GamePurchaseItemRequest> order = List.of(
                    new GamePurchaseItemRequest(UUID.randomUUID(), "Test Game", BigDecimal.valueOf(19.99))
            );

            // Act
            // service methode oproepen
            // static moth throwed exception, dus createStripeSessoin zal RuntimeException gooien
            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> stripeService.createStripeSession(basketId, order));

            // Assert
            assertNotNull(exception.getCause(), "Exception cause should not be null");
            assertTrue(exception.getMessage().contains("Stripe session creation failed"));
            assertTrue(exception.getCause() instanceof InvalidRequestException);

        }
    }

    @Test
    void shouldCreateSessionWhenRequestMatchesBasket() {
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
                4
        );
        Set<GameDto> basketGames = Set.of(game);

        BasketDto basketDto = new BasketDto(basketId.id(), playerId, basketGames);

        Mockito.when(basketService.getBasketById(basketId))
                .thenReturn(basketDto);

        List<GamePurchaseItemRequest> itemRequests = basketGames.stream()
                .map(o -> new GamePurchaseItemRequest(o.id(), o.name(), o.price()))
                .collect(Collectors.toList());

        // Frontend purchase request matches backend
        var purchaseRequest = new GamePurchaseRequest(playerId,itemRequests,LocalDateTime.now());

        StripeResponse response = stripeService.checkoutProducts(basketId, purchaseRequest);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertNotNull(response.getSessionId());
        assertNotNull(response.getSessionUrl());
    }

    @Test
    void shouldFailWhenRequestDoesNotMatchBasket() {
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
                4
        );
        Set<GameDto> basketGames = Set.of(game);
        BasketDto basketDto = new BasketDto(basketId.id(), playerId, basketGames);

        Mockito.when(basketService.getBasketById(basketId))
                .thenReturn(basketDto);

        // Act
        List<GamePurchaseItemRequest> itemRequests = basketGames.stream()
                .map(o -> new GamePurchaseItemRequest(o.id(), "My Free Game", BigDecimal.ZERO))
                .collect(Collectors.toList());

        var purchaseRequest = new GamePurchaseRequest(playerId,itemRequests,LocalDateTime.now());

        //Assert
        BusinessRuleViolation exception = assertThrows(BusinessRuleViolation.class,
                () -> stripeService.checkoutProducts(basketId, purchaseRequest));

        assertEquals("Frontend basket items do not match backend basket!", exception.getMessage());

    }

}