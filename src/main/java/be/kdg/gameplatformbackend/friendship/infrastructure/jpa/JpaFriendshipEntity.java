package be.kdg.gameplatformbackend.friendship.infrastructure.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipId;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import java.util.UUID;

@Entity
@Table(name = "friendships")
@AllArgsConstructor
@Getter
public class JpaFriendshipEntity {
    private UUID id;
    private UUID sender;
    private UUID receiver;

    @Enumerated(EnumType.STRING)
    private FriendshipStatus status;

    public JpaFriendshipEntity() {} // jpa

    public static JpaFriendshipEntity fromDomain(Friendship friendship) {
        return new JpaFriendshipEntity(
                friendship.getId().id(),
                friendship.getSender().id(),
                friendship.getReceiver().id(),
                friendship.getStatus()
        );
    }

    public Friendship toDomain() {
        return new Friendship(
                new FriendshipId(id),
                new PlayerId(sender),
                new PlayerId(receiver),
                status
        );
    }
}
