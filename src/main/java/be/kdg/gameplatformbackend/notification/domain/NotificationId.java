package be.kdg.gameplatformbackend.notification.domain;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record NotificationId(UUID id) {
    public NotificationId {
        Assert.notNull(id, "value must not be null");
    }
}
