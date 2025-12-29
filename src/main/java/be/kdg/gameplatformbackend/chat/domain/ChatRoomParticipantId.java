package be.kdg.gameplatformbackend.chat.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record ChatRoomParticipantId(UUID id) {
    public ChatRoomParticipantId {
        Assert.notNull(id, "value must not be null");
    }
}
