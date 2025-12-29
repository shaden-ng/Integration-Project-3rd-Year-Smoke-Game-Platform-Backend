package be.kdg.gameplatformbackend.friendship.domain;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.exception.FriendRequestException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Entity
@AllArgsConstructor
@Getter
public class Friendship {
    private FriendshipId id;
    private PlayerId sender;
    private PlayerId receiver;
    private FriendshipStatus status;

    public Friendship(FriendshipId id, PlayerId sender, PlayerId receiver) { //only for adding new friends
        if (sender.equals(receiver)) {
            throw new FriendRequestException("Cannot send friend request to self.");
        }
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.status = FriendshipStatus.PENDING;
    }

    public void accept(PlayerId sender) {
        if (!sender.equals(receiver)) {
            throw new FriendRequestException("Only receiver can accept");
        }
        this.status = FriendshipStatus.ACCEPTED;
    }
}
