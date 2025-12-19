package be.kdg.gameplatformbackend.chat.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record ChatRoomId(UUID id) {
    public ChatRoomId {
        Assert.notNull(id, "ChatRoomId cannot be null");
    }
}