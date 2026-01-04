package be.kdg.gameplatformbackend.lobby.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jmolecules.ddd.annotation.Entity;

@Entity
@Getter
@AllArgsConstructor
public class LobbyPlayer {

    private final PlayerId playerId;
    private final String userName;
    private final String profilePicture;
    private final PlayerType playerType;
    @Setter
    private boolean isReady;

}

