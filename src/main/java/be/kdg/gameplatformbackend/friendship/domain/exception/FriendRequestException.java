package be.kdg.gameplatformbackend.friendship.domain.exception;

public class FriendRequestException extends RuntimeException {
    public FriendRequestException(String message) {
        super("FriendRequestException! " + message);
    }
}
