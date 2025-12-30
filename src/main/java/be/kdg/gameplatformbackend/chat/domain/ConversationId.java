package be.kdg.gameplatformbackend.chat.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ValueObject
public record ConversationId(UUID id) {
    public ConversationId {
        Assert.notNull(id, "ConversationId cannot be null");
    }
    public static ConversationId between(PlayerId player1, PlayerId player2) {
    UUID conversationId = UUID.nameUUIDFromBytes(
            Stream.of(player1.id(), player2.id())
                    .sorted()
                    .map(UUID::toString)
                    .collect(Collectors.joining(":"))
                    .getBytes(StandardCharsets.UTF_8)
    );

        return new ConversationId(conversationId);
    }
}

