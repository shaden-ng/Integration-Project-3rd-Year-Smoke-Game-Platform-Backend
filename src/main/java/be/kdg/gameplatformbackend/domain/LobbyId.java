package be.kdg.gameplatformbackend.domain;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record LobbyId(UUID id) {
    public LobbyId {
        Assert.notNull(id, "value must not be null");
    }
}