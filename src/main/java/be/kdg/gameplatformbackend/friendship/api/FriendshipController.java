package be.kdg.gameplatformbackend.friendship.api;

import be.kdg.gameplatformbackend.friendship.api.dto.FriendshipDto;
import be.kdg.gameplatformbackend.friendship.application.FriendshipService;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/friends")
public class FriendshipController {
    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @PostMapping("{senderId}/{receiverId}")
    public ResponseEntity<FriendshipDto> addFriend(@PathVariable UUID senderId, @PathVariable UUID receiverId) {
        final Friendship friendship = friendshipService.addFriend(senderId, receiverId);
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.fromDomain(friendship));
    }

    @GetMapping("{senderId}/{receiverId}")
    public ResponseEntity<FriendshipDto> getFriendship(@PathVariable UUID senderId, @PathVariable UUID receiverId) {
        return ResponseEntity.ok(
                FriendshipDto.fromDomain(
                        friendshipService.getFriendship(senderId, receiverId)
                )
        );
    }
}
