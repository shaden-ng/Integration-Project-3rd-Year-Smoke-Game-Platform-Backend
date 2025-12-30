package be.kdg.gameplatformbackend.chat.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record MessageId(UUID id) {
    public MessageId {
        Assert.notNull(id, "MessageId cannot be null");
    }
}
