package be.kdg.gameplatformbackend.account.domain.player;

import be.kdg.gameplatformbackend.games.domain.Game;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Identity;

import java.util.Set;

@Getter
@AllArgsConstructor
public class Basket {
    @Identity
    private BasketId basketId;
    private PlayerId playerId;
    private Set<Game> gameSet;

}
