package be.kdg.gameplatformbackend.shared.infrastructure.stripe;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class StripeService {
    @Value("${stripe.secretKey}")
    private String secretKey;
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
        Event event = Webhook.constructEvent(payload,sigHeader, end
    }
}
