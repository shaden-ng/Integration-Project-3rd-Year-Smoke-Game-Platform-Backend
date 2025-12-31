package be.kdg.gameplatformbackend.games;

import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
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
        if (!(o instanceof GameId other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}