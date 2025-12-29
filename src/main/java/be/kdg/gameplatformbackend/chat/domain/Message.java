package be.kdg.gameplatformbackend.chat.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import jakarta.persistence.EmbeddedId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;

@Entity
@Getter
public class Message {

    @EmbeddedId
    private final MessageId id;
    private final ChatRoomId chatRoomId;
    private final PlayerId senderId;
    private final String senderUsername;
    private final String content;
    private final LocalDateTime timestamp;
    private final boolean systemMessage;

    public Message(final MessageId id, final ChatRoomId chatRoomId, PlayerId senderId, String senderUsername, String content) {
        validateContent(content);
        this.id = id;
        this.chatRoomId = chatRoomId;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.systemMessage = false;
    }

    // for system messages
    public Message(final MessageId id, final ChatRoomId chatRoomId, final PlayerId senderId,
                   String senderUsername, String content, LocalDateTime timestamp, boolean systemMessage) {
        this.id = id;
        this.chatRoomId = chatRoomId;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content;
        this.timestamp = timestamp;
        this.systemMessage = systemMessage;
    }

    // for system messages
    private Message(final MessageId id, final ChatRoomId chatRoomId, String content) {
        validateContent(content);

        this.id = id;
        this.chatRoomId = chatRoomId;
        this.senderId = null;
        this.senderUsername = "System";
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.systemMessage = true;
    }

    public static Message createSystemMessage(final MessageId id, final ChatRoomId chatRoomId, String content) {
        return new Message(id, chatRoomId, content);
    }

    private void validateContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }
        if (content.length() > 1000) {
            throw new IllegalArgumentException("Message content cannot exceed 1000 characters");
        }
    }
}