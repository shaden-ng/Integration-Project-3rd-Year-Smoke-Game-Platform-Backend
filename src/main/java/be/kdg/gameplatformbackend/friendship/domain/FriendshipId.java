package be.kdg.gameplatformbackend.friendship.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record FriendshipId(UUID id) {
    public FriendshipId {
        Assert.notNull(id, "FriendshipId must not be null");
    }
}
