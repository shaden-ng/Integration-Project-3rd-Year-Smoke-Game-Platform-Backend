package be.kdg.gameplatformbackend.account.domain;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record LibraryItemId(UUID id) {
    public LibraryItemId {
        Assert.notNull(id, "value must not be null");
    }
}