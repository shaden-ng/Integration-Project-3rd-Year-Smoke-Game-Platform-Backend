package be.kdg.gameplatformbackend.shared.infrastructure.stripe;
import be.kdg.gameplatformbackend.account.application.BasketService;
import be.kdg.gameplatformbackend.account.application.LibraryItemService;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.LineItemCollection;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.model.LineItem;

import com.stripe.param.checkout.SessionListLineItemsParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class StripeService {
    @Value("${stripe.secretKey}")
    private String secretKey;
    @Value("${stripe.webhookSec}")
    private String webhookSecret;

    private BasketService basketService;
    private LibraryItemService libraryService;

    public StripeService(BasketService basketService, LibraryItemService libraryService) {
        this.basketService = basketService;
        this.libraryService = libraryService;
    }


    protected StripeResponse createStripeSession(BasketId basketId, List<GamePurchaseItemRequest> order) {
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
                "http://localhost:8888/example/orderTracking.html?orderId=%s", basketId
        );
        //todo: frontend cancel page for order
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl("http://localhost:8888/example/ordercancel.html")
                .putMetadata("basketId", basketId.toString())
                .addAllLineItem(lineItems)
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
        return createStripeSession(basketId, purchase.items());
    }


    public void handleWebhook(String payload, String sigHeader) {
        Event event;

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
                System.out.println("Unhandled event type: " + event.getType());
        }
    }

    private void handleCheckoutSessionCompleted(Event event) {
        Session session = (Session) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Unable to deserialize session"));



        String customerId = session.getCustomer();
        SessionListLineItemsParams params = SessionListLineItemsParams.builder()
                .setLimit(100L)
                .build();
        LineItemCollection lineItems;
        try {
            lineItems = session.listLineItems(params);
        } catch (StripeException e) {
            throw new RuntimeException("Failed to fetch line items from Stripe", e);
        }

        //all purchased games
        List<UUID> purchasedGameIds = lineItems.getData().stream()
                .map(li -> UUID.fromString(li.getPrice().getProductObject().getMetadata().get("gameId")))
                .toList();

        //other services
        String basketIdStr = session.getMetadata().get("basketId");
        BasketId basketId = new BasketId(UUID.fromString(basketIdStr));

        basketService.checkout(basketId);



        System.out.println("Processed checkout for customer " + customerId + ", items: " + purchasedGameIds);
    }
}
