package be.kdg.gameplatformbackend.chat.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record ChatRoomId(UUID id) {
    public ChatRoomId() {
        this(UUID.randomUUID());
    }//TODO
}