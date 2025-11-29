package be.kdg.gameplatformbackend.shared.domain;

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
        return new NotFoundException("Restaurant [" + id + "] not found");
    }

}