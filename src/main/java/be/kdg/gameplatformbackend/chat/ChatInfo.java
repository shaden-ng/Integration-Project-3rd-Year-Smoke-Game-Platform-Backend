package be.kdg.gameplatformbackend.chat;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoom;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ChatInfo(
        UUID chatRoomId,
        List<UUID> participantIds,
        LocalDateTime createdAt,
        boolean isClosed
) {
    public static ChatInfo from(ChatRoom chatRoom) {
        return new ChatInfo(
                chatRoom.getId().id(),
                chatRoom.getParticipantIds().stream().map(PlayerId::id).toList(),
                chatRoom.getCreatedAt(),
                chatRoom.isClosed()
        );
    }
}
