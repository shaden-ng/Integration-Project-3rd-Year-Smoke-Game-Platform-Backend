package be.kdg.gameplatformbackend.lobby.domain;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Entity
@Getter
@AllArgsConstructor
public class LobbyPlayer {

    private final PlayerId playerId;
    private final String userName;
    private final String profilePicture;
    private boolean isReady;

    public void setReady(boolean ready) {
        this.isReady = ready;
    }
}

