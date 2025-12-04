package be.kdg.gameplatformbackend.integration;

import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.StripeService;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {StripeService.class})
class StripeServiceIntegrationTest {
    @Autowired
    private StripeService stripeService;
    @MockitoBean
    private BasketService basketService;
    private static final Logger logger = LoggerFactory.getLogger(StripeService.class);
    @Test
    void shouldCreateStripeSession() {
        var basketId = new BasketId(UUID.randomUUID());
        List<GamePurchaseItemRequest> order = List.of(
                new GamePurchaseItemRequest(UUID.randomUUID(), "Test Game", BigDecimal.valueOf(19.99))
        );

        StripeResponse response = stripeService.createStripeSession(basketId,order);
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertNotNull(response.getSessionId());
        assertNotNull(response.getSessionUrl());
        logger.info("Stripe session: "+response.getSessionUrl());

    }
}