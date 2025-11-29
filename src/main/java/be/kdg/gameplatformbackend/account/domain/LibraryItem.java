package be.kdg.gameplatformbackend.account.domain;

import be.kdg.gameplatformbackend.shared.domain.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
public class LibraryItem {

    private final LibraryItemId id;
    private final GameId gameId;
    private final PlayerId playerId;
    private final LocalDateTime purchaseTime;
    private String score;
    private long playTime;
    private boolean isFavourite;
    private Statistic statistics;

    public void updateScore(String score) { this.score = score; }
    public void addPlayTime(long time) { this.playTime += time; }
    public void toggleFavourite() { this.isFavourite = !this.isFavourite; }
    public void updateStatistics(Statistic stats) { this.statistics = stats; }
}
