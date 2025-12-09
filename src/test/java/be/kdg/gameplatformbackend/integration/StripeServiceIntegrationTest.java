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
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.LineItemCollection;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionListLineItemsParams;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.stripe.model.checkout.Session;
import com.stripe.exception.InvalidRequestException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;

@SpringBootTest(classes = {StripeService.class})
class StripeServiceIntegrationTest {


}