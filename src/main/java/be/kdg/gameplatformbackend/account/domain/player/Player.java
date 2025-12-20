package be.kdg.gameplatformbackend.account.domain.player;

import be.kdg.gameplatformbackend.account.PlayerId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

@AggregateRoot
@Getter
@AllArgsConstructor
public class Player {

    private final PlayerId id;
    private final String userName;
    private final String email;
    private final String password;
    private final String profilePicture;

    private Preferences preferences;
    private int points;

    public void updatePreferences(Preferences preferences) {
        this.preferences = preferences;
    }

    public void addPoints(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Points cannot be negative");
        this.points += amount;
    }
}