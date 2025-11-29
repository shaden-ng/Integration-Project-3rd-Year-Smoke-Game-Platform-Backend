package be.kdg.gameplatformbackend.account.domain.statistic;

import be.kdg.gameplatformbackend.account.domain.library.LibraryItemId;
import lombok.*;
import org.jmolecules.ddd.annotation.Entity;

@Entity
@Getter
@AllArgsConstructor
public class Statistic {

    private final StatisticId id;
    private final LibraryItemId libraryItemId;

    private int gamesPlayed;
    private int gamesWon;
    private int gamesLost;

    public void recordWin() {
        gamesPlayed++;
        gamesWon++;
    }

    public void recordLoss() {
        gamesPlayed++;
        gamesLost++;
    }

    public void reset() {
        gamesPlayed = 0;
        gamesWon = 0;
        gamesLost = 0;
    }
}
