package be.kdg.gameplatformbackend.games;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "value must not be null");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GameId(UUID id1))) return false;
        return id.equals(id1);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}