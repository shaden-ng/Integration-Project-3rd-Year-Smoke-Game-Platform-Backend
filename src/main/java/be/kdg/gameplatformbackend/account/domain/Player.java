package be.kdg.gameplatformbackend.account.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.*;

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

    private final List<LibraryItem> library = new ArrayList<>();

    public void addGameToLibrary(LibraryItem item) {
        if (item == null) throw new IllegalArgumentException("LibraryItem cannot be null");
        boolean exists = library.stream().anyMatch(li -> li.getGameId().equals(item.getGameId()));
        if (!exists) {
            library.add(item);
        }
    }

    public void updatePreferences(Preferences preferences) {
        this.preferences = preferences;
    }

    public void addPoints(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Points cannot be negative");
        this.points += amount;
    }
}
