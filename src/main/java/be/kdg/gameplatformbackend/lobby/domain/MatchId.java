package be.kdg.gameplatformbackend.lobby.domain;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record MatchId(UUID id) {
    public MatchId {
        Assert.notNull(id, "value must not be null");
    }
}
