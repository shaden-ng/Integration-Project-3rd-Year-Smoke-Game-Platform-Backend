package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.BasketRepository;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.StripeResponse;
import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.domain.GameRepository;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class StripeServiceIntegrationTest {
    @Autowired
    private StripeService stripeService;
    @Autowired
    private BasketService basketService;
    @Autowired
    private BasketRepository basketRepository;
    @Autowired
    private GameRepository gameRepository;

    @Test
    void shouldCreatePaymentSession() {
        // Arrange e
        UUID playerId = UUID.randomUUID();
        GameId gameId = new GameId(UUID.randomUUID());
        String[] screenshots = {};
        String[] requirements = {};
        String[] features = {};
        gameRepository.addGame(new Game(
                gameId, "Test Game", "", BigDecimal.valueOf(19.99),
                "", 1, 4,"","",screenshots,requirements,features,"TestTeam",LocalDateTime.now(),false));

        Basket basket = new Basket(new BasketId(UUID.randomUUID()), new PlayerId(playerId), new HashSet<>());
        basket.addGame(gameId);
        basketRepository.save(basket);

        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(gameId.id(), "Test Game", BigDecimal.valueOf(19.99))
        );

        // Act
        StripeResponse response = stripeService.createStripeSession(basket.getBasketId(), order);

        // Assert
        assertEquals("SUCCESS", response.getStatus());
        assertNotNull(response.getSessionId());
        assertNotNull(response.getSessionUrl());
        assertTrue(response.getSessionUrl().contains("checkout"));
    }


    @Test
    void shouldFailWhenStripeApiThrowsException() {
        //Arrange
        String invalidKey = "sk_test_invalid_key";
        String webhookSecret = "whsec_test";

        StripeService stripeServiceWithInvalidKey = new StripeService(basketService, invalidKey, webhookSecret);

        var basketId = new BasketId(UUID.randomUUID());
        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(UUID.randomUUID(), "Test Game", BigDecimal.valueOf(19.99))
        );

        // Act + Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> stripeServiceWithInvalidKey.createStripeSession(basketId, order));

        assertTrue(exception.getMessage().contains("Stripe session creation failed"));
    }

    @Test
    void shouldCreateSessionWhenRequestMatchesBasket() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        BasketId basketId = new BasketId(UUID.randomUUID());

        GameId gameId = new GameId(UUID.randomUUID());
        String[] screenshots = {};
        String[] requirements = {};
        String[] features = {};
        gameRepository.addGame(new Game(
                gameId, "Test Game", "", BigDecimal.valueOf(19.99),
                "", 1, 4,"","",screenshots,requirements,features,"TestTeam",LocalDateTime.now(),false));


        Set<GameId> gamesInBasket = new HashSet<>();
        gamesInBasket.add(gameId);
        Basket basket = new Basket(basketId, new PlayerId(playerId), gamesInBasket);
        basketRepository.save(basket);

        List<GamePurchaseItemRequest> validItems = List.of(
                new GamePurchaseItemRequest(gameId.id(), "Test Game", BigDecimal.valueOf(19.99))
        );
        GamePurchaseRequest validPurchase = new GamePurchaseRequest(playerId, validItems, LocalDateTime.now());

        //act
        StripeResponse response = stripeService.checkoutProducts(basketId, validPurchase);

        // Assert
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertNotNull(response.getSessionId());
        assertNotNull(response.getSessionUrl());
        assertTrue(response.getSessionUrl().contains("checkout"));
    }

    @Test
    void shouldFailWhenRequestDoesNotMatchBasket() {
        //Arrange
        var basketId = new BasketId(UUID.randomUUID());
        var playerId = new PlayerId(UUID.randomUUID());

        GameId gameId = new GameId(UUID.randomUUID());
        String[] screenshots = {};
        String[] requirements = {};
        String[] features = {};
        gameRepository.addGame(new Game(
                gameId, "Test Game", "", BigDecimal.valueOf(19.99),
                "", 1, 4,"","",screenshots,requirements,features,"TestTeam",LocalDateTime.now(),false));


        Set<GameId> gamesInBasket = new HashSet<>();
        gamesInBasket.add(gameId);
        Basket basket = new Basket(basketId, playerId, gamesInBasket);
        basketRepository.save(basket);

        List<GamePurchaseItemRequest> invalidItems = List.of(
                new GamePurchaseItemRequest(gameId.id(), "Fake Game", BigDecimal.ZERO)
        );
        GamePurchaseRequest invalidPurchase = new GamePurchaseRequest(playerId.id(), invalidItems, LocalDateTime.now());

        // Act & Assert
        BusinessRuleViolation exception = assertThrows(BusinessRuleViolation.class,
                () -> stripeService.checkoutProducts(basket.getBasketId(), invalidPurchase));

        assertEquals("Frontend basket items do not match backend basket!", exception.getMessage());
    }

    @Test
    void shouldCheckoutBasketSuccessfully() {
        //Arrange
        UUID playerId = UUID.randomUUID();

        GameId gameId = new GameId(UUID.randomUUID());
        String[] screenshots = {};
        String[] requirements = {};
        String[] features = {};
        gameRepository.addGame(new Game(
                gameId, "Test Game", "", BigDecimal.valueOf(19.99),
                "", 1, 4,"","",screenshots,requirements,features,"TestTeam",LocalDateTime.now(),false));

        Set<GameId> games = new HashSet<>();
        Basket basket = new Basket(new BasketId(UUID.randomUUID()), new PlayerId(playerId),games);
        basket.addGame(gameId);
        basketRepository.save(basket);

        List<GamePurchaseItemRequest> items = List.of(new GamePurchaseItemRequest(gameId.id(), "Test Game", BigDecimal.valueOf(19.99)));
        var purchaseRequest = new GamePurchaseRequest(playerId, items, LocalDateTime.now());

        // Act
        StripeResponse response = stripeService.checkoutProducts(basket.getBasketId(), purchaseRequest);

        // Assert
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertNotNull(response.getSessionId());
        assertNotNull(response.getSessionUrl());
    }
}