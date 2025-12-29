package be.kdg.gameplatformbackend.chat.api.dtos;

import be.kdg.gameplatformbackend.chat.domain.Message;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageDto(
        UUID id,
        UUID chatRoomId,
        UUID senderId,
        String senderUsername,
        String content,
        LocalDateTime timestamp,
        boolean systemMessage
) {
    public static MessageDto from(Message message) {
        return new MessageDto(
                message.getId().id(),
                message.getChatRoomId().id(),
                message.getSenderId() != null ? message.getSenderId().id() : null,
                message.getSenderUsername(),
                message.getContent(),
                message.getTimestamp(),
                message.isSystemMessage()
        );
    }
}