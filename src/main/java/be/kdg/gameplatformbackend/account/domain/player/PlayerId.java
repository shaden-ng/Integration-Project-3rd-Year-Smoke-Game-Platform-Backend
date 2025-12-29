package be.kdg.gameplatformbackend.account.domain.player;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record PlayerId(UUID id) {
    public PlayerId {
        Assert.notNull(id, "PlayerId must not be null");
    }
}