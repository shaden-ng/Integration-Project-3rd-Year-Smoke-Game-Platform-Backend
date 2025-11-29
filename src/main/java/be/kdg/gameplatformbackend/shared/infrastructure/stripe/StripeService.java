package be.kdg.gameplatformbackend.shared.infrastructure.stripe;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseItemRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.shared.infrastructure.stripe.dtos.StripeResponse;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class StripeService {
    @Value("${stripe.secretKey}")
    private String secretKey;
    protected StripeResponse createStripeSession(List<GamePurchaseItemRequest> order) {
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

        String successUrl = String.format(
                "http://localhost:8888/example/orderTracking.html?orderId=%s", 0
        );

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl("http://localhost:8081/src/html/ordercancel.html")
                .setShippingAddressCollection(
                        SessionCreateParams.ShippingAddressCollection.builder()
                                .addAllowedCountry(SessionCreateParams.ShippingAddressCollection.AllowedCountry.FR)
                                .addAllowedCountry(SessionCreateParams.ShippingAddressCollection.AllowedCountry.NL)
                                .addAllowedCountry(SessionCreateParams.ShippingAddressCollection.AllowedCountry.BE)
                                .build()
                )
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
    public StripeResponse checkoutProducts(GamePurchaseRequest purchase) {
        return createStripeSession(purchase.items());
    }

}
