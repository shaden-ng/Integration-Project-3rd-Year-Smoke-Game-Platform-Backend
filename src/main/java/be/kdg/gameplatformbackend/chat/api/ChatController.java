package be.kdg.gameplatformbackend.chat.api;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.api.dtos.ChatRoomDto;
import be.kdg.gameplatformbackend.chat.api.dtos.CreateChatroomRequest;
import be.kdg.gameplatformbackend.chat.api.dtos.MessageDto;
import be.kdg.gameplatformbackend.chat.api.dtos.SendMessageRequest;
import be.kdg.gameplatformbackend.chat.application.ChatService;
import be.kdg.gameplatformbackend.chat.domain.*;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/rooms/lobby")
    public ResponseEntity<ChatRoomDto> createLobbyChatRoom(
            @Valid @RequestBody CreateChatroomRequest request) {

        ChatRoom chatRoom = chatService.createLobbyChatRoom(
                new LobbyId(request.lobbyId()),
                request.participantIds().stream()
                        .map(PlayerId::new)
                        .toList()
        );

        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/match")
    public ResponseEntity<ChatRoomDto> createMatchChatRoom(
            @Valid @RequestBody CreateChatroomRequest request) {

        ChatRoom chatRoom = chatService.createMatchChatRoom(
                new LobbyId(request.lobbyId()),
                request.participantIds().stream()
                        .map(PlayerId::new)
                        .toList()
        );

        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @GetMapping("/rooms/lobby/{lobbyId}")
    public ResponseEntity<ChatRoomDto> getLobbyChatRoom(@PathVariable UUID lobbyId) {
        ChatRoom chatRoom = chatService.getChatRoomByLobby(
                ChatRoomType.LOBBY, 
                new LobbyId(lobbyId)
        );
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @GetMapping("/rooms/match/{lobbyId}")
    public ResponseEntity<ChatRoomDto> getMatchChatRoom(@PathVariable UUID lobbyId) {
        ChatRoom chatRoom = chatService.getChatRoomByLobby(
                ChatRoomType.MATCH, 
                new LobbyId(lobbyId)
        );
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @GetMapping("/rooms/{chatRoomId}")
    public ResponseEntity<ChatRoomDto> getChatRoom(@PathVariable UUID chatRoomId) {
        ChatRoom chatRoom = chatService.getChatRoom(new ChatRoomId(chatRoomId));
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @GetMapping("/rooms/{chatRoomId}/messages/all")
    public ResponseEntity<List<MessageDto>> getAllMessages(@PathVariable UUID chatRoomId) {
        List<Message> messages = chatService.getAllMessages(new ChatRoomId(chatRoomId));
        return ResponseEntity.ok(
                messages.stream()
                        .map(MessageDto::from)
                        .toList()
        );
    }

    @GetMapping("/rooms/{chatRoomId}/messages")
    public ResponseEntity<Page<MessageDto>> getMessages(
            @PathVariable UUID chatRoomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        Page<Message> messages = chatService.getMessages(
                new ChatRoomId(chatRoomId), 
                page, 
                size
        );
        return ResponseEntity.ok(messages.map(MessageDto::from));
    }

    @PostMapping("/rooms/{chatRoomId}/messages")
    public ResponseEntity<MessageDto> sendMessage(
            @PathVariable UUID chatRoomId,
            @Valid @RequestBody SendMessageRequest request,
            @RequestHeader("X-Player-Id") UUID playerId) {

        Message message = chatService.sendMessage(
                new ChatRoomId(chatRoomId),
                new PlayerId(playerId),
                request.content()
        );

        return ResponseEntity.ok(MessageDto.from(message));
    }

    @PostMapping("/rooms/{chatRoomId}/close")
    public ResponseEntity<Void> closeChatRoom(@PathVariable UUID chatRoomId) {
        chatService.closeChatRoom(new ChatRoomId(chatRoomId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/rooms/private")
    public ResponseEntity<ChatRoomDto> createPrivateChatRoom(
            @RequestHeader("X-Player-Id") UUID playerId,
            @RequestParam UUID otherPlayerId) {

        ChatRoom chatRoom = chatService.createPrivateChatRoom(
                new PlayerId(playerId),
                new PlayerId(otherPlayerId)
        );
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

     @GetMapping("/rooms/private")
     public ResponseEntity<List<ChatRoomDto>> getMyPrivateChats(
             @RequestHeader("X-Player-Id") UUID playerId) {

         List<ChatRoom> chatRooms = chatService.getPrivateChatsForPlayer(new PlayerId(playerId));
         return ResponseEntity.ok(
                 chatRooms.stream()
                         .map(ChatRoomDto::from)
                         .toList()
         );
     }

    @GetMapping("/rooms/private/with/{otherPlayerId}")
    public ResponseEntity<ChatRoomDto> getPrivateChatWith(
            @RequestHeader("X-Player-Id") UUID playerId,
            @PathVariable UUID otherPlayerId) {

        ChatRoom chatRoom = chatService.getPrivateChatBetweenPlayers(
                new PlayerId(playerId),
                new PlayerId(otherPlayerId)
        );
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }
}