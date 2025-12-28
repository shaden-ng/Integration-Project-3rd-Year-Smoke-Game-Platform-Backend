package be.kdg.gameplatformbackend.friendship.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FriendsExceptionsHandler {
    @ExceptionHandler(FriendRequestException.class)
    public ResponseEntity<String> handleAiPlayerException(FriendRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
