package be.kdg.gameplatformbackend.friendship.api.dto;

import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record FriendshipDto(UUID id, UUID senderId, UUID receiverId, String status) {
    public static FriendshipDto fromDomain(final Friendship friendship) {
        return new FriendshipDto(
                friendship.getId().id(),
                friendship.getSender().id(),
                friendship.getReceiver().id(),
                friendship.getStatus().toString()
        );
    }
}
