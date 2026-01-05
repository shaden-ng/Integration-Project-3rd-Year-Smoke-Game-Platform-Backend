package be.kdg.gameplatformbackend.friendship.api;

import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.friendship.api.dto.FriendshipDto;
import be.kdg.gameplatformbackend.friendship.application.FriendshipService;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/friends")
public class FriendshipController {
    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @PostMapping("/{receiverId}")
    public ResponseEntity<FriendshipDto> addFriend(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID receiverId) {
        //TODO send or create notification
        UUID senderId = UUID.fromString(jwt.getSubject());
        final Friendship friendship = friendshipService.addFriend(senderId, receiverId);
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.fromDomain(friendship));
    }

    @GetMapping("/{receiverId}")
    public ResponseEntity<FriendshipDto> getFriendship(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID receiverId) {
        UUID senderId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(
                FriendshipDto.fromDomain(
                        friendshipService.getFriendship(senderId, receiverId)
                )
        );
    }

    @PutMapping("/{senderId}")
    public ResponseEntity<FriendshipDto> acceptFriendRequest(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID senderId) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        //TODO send or create notification
        return ResponseEntity.ok(
                FriendshipDto.fromDomain(
                        friendshipService.acceptFriendRequest(playerId, senderId)
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<PlayerInfo>> getFriendship(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(friendshipService.getFriends(playerId));
    }

    @DeleteMapping("/{senderId}")
    public ResponseEntity<Void> removeFriendRequest(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID senderId) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        friendshipService.rejectFriendRequest(playerId, senderId);
        return ResponseEntity.noContent().build();
    }
}
