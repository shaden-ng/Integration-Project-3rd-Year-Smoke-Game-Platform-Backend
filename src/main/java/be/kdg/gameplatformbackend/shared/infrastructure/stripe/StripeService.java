package be.kdg.gameplatformbackend.shared.infrastructure.stripe;

import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.LineItemCollection;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionListLineItemsParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class StripeService {
    @Value("${stripe.secretKey}")
    private String secretKey;
    @Value("${stripe.webhookSec}")
    private String webhookSecret;
    private final BasketService basketService;
    private static final Logger logger = LoggerFactory.getLogger(StripeService.class);
    public StripeService(BasketService basketService) {
        this.basketService = basketService;
    }
    public StripeService(BasketService basketService,
                         @Value("${stripe.secretKey}") String secretKey,
                         @Value("${stripe.webhookSec}") String webhookSecret) {
        this.basketService = basketService;
        this.secretKey = secretKey;
        this.webhookSecret = webhookSecret;
    }

    public StripeResponse createStripeSession(BasketId basketId, List<GamePurchaseItemRequest> order) {
        Stripe.apiKey = secretKey;
        List<SessionCreateParams.LineItem> lineItems = order.stream()
                .map(orderPayment -> {
                    SessionCreateParams.LineItem.PriceData.ProductData productData =
                            SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                    .setName(orderPayment.name())
                                    .build();

                    Long stripeAmount = orderPayment.price()
                            .multiply(BigDecimal.valueOf(100))
                            .longValue();

                    SessionCreateParams.LineItem.PriceData priceData =
                            SessionCreateParams.LineItem.PriceData.builder()
                                    .setCurrency("EUR")
                                    .setUnitAmount(stripeAmount)
                                    .setProductData(productData)
                                    .build();

                    return SessionCreateParams.LineItem.builder()
                            .setQuantity(1L)
                            .setPriceData(priceData)
                            .build();
                }).toList();

        //todo: frontend succes page for order
        String successUrl = String.format(
                "http://localhost:8888/example/orderTracking.html?orderId=%s", basketId.id()
        );
        //todo: frontend cancel page for order
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl("http://localhost:8888/example/ordercancel.html")
                .addAllLineItem(lineItems)
                .putMetadata("basketId", basketId.id().toString())
                .build();


        Session session;
        try {
            session = Session.create(params);
        } catch (StripeException e) {
            throw new RuntimeException("Stripe session creation failed", e);
        }
        return new StripeResponse(
                "SUCCESS",
                "Payment session created",
                session.getId(),
                session.getUrl()
        );
    }

    @Transactional
    public StripeResponse checkoutProducts(BasketId basketId, GamePurchaseRequest purchase) {
        var basket = basketService.getBasketById(basketId);

        List<GamePurchaseItemRequest> orderItems = basket.games().stream()
                .map(game -> new GamePurchaseItemRequest(
                        game.id(),
                        game.name(),
                        game.price()
                ))
                .toList();

        boolean allIdMatch = purchase.items().stream()
                .allMatch(reqItem ->
                        orderItems.stream()
                                .anyMatch(b -> b.gameId().equals(reqItem.gameId()))
                );
        boolean allPriceMatch = purchase.items().stream()
                .allMatch(reqItem ->
                        orderItems.stream()
                                .anyMatch(b -> b.price().equals(reqItem.price()))
                );

        boolean exactMatch = purchase.items().size() == orderItems.size()
                && allIdMatch
                && allPriceMatch;

        if (!exactMatch) throw new BusinessRuleViolation("Frontend basket items do not match backend basket!");

        return createStripeSession(basketId, orderItems);
    }

    public void handleWebhook(String payload, String sigHeader) {
        Event event;

        // Verify webhook signature
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            throw new RuntimeException("Invalid Stripe webhook signature", e);
        }

        switch (event.getType()) {
            case "checkout.session.completed":
                handleCheckoutSessionCompleted(event);
                break;
            default:
                logger.info("Unhandled event type: " + event.getType());
        }
    }

    private void handleCheckoutSessionCompleted(Event event) {
        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        Session session;

        if (deserializer.getObject().isPresent()) {
            session = (Session) deserializer.getObject().get();
        } else {
            String rawJson = deserializer.getRawJson();
            try {
                ObjectMapper mapper = new ObjectMapper();
                session = mapper.readValue(rawJson, Session.class);
            } catch (Exception e) {
                throw new RuntimeException("Unable to parse session from raw JSON", e);
            }
        }

        String basketIdStr = session.getMetadata().get("basketId");
        BasketId basketId = new BasketId(UUID.fromString(basketIdStr));

        try {
            LineItemCollection lineItems = session.listLineItems(
                    SessionListLineItemsParams.builder().setLimit(100L).build()
            );
        } catch (StripeException e) {
            throw new RuntimeException("Failed to fetch line items", e);
        }

        basketService.checkout(basketId);
    }
}
