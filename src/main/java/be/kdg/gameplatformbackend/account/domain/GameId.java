package be.kdg.gameplatformbackend.account.domain;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "value must not be null");
    }
}