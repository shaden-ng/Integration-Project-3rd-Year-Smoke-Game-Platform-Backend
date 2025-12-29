package be.kdg.gameplatformbackend.chat.api.dtos;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoom;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ChatRoomDto(
        UUID id,
        ChatRoomType type,
        UUID lobbyId,
        UUID conversationId,
        List<UUID> participantIds,
        LocalDateTime createdAt,
        LocalDateTime closedAt,
        boolean isClosed
) {
    public static ChatRoomDto from(ChatRoom chatRoom) {
        return new ChatRoomDto(
                chatRoom.getId().id(),
                chatRoom.getType(),
                chatRoom.getLobbyId() != null ? chatRoom.getLobbyId().id() : null,
                chatRoom.getConversationId() != null ? chatRoom.getConversationId().id() : null,
                chatRoom.getParticipantIds().stream()
                        .map(PlayerId::id)
                        .toList(),
                chatRoom.getCreatedAt(),
                chatRoom.getClosedAt(),
                chatRoom.isClosed()
        );
    }
}
