package be.kdg.gameplatformbackend.account.domain.statistic;

import org.jmolecules.ddd.annotation.*;
import org.springframework.util.*;

import java.util.*;

@ValueObject
public record StatisticId(UUID id) {
    public StatisticId {
        Assert.notNull(id, "value must not be null");
    }
}