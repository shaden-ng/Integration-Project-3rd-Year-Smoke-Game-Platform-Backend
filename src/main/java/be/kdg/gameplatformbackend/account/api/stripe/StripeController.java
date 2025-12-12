package be.kdg.gameplatformbackend.account.api.stripe;

import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.GamePurchaseRequest;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.dtos.StripeResponse;
import be.kdg.gameplatformbackend.account.infrastructure.stripe.StripeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/stripe")
public class StripeController {
    private final StripeService stripeService;

    public StripeController(StripeService stripeService) {
        this.stripeService = stripeService;
    }
    @PostMapping("/checkout/{basketId}")
    public ResponseEntity<StripeResponse> checkoutProducts(@Valid @RequestBody GamePurchaseRequest purchaseRequest, @PathVariable UUID basketId){
        StripeResponse stripeResponse = stripeService.checkoutProducts(new BasketId(basketId), purchaseRequest);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(stripeResponse);
    }
}
