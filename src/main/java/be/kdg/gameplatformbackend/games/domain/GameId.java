package be.kdg.gameplatformbackend.games.domain;

import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "value must not be null");
    }
    public NotFoundException notFound() {
        return new NotFoundException("Game [" + id + "] not found");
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