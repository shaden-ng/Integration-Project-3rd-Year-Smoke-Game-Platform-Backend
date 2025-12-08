package be.kdg.gameplatformbackend.account.domain.library;

import be.kdg.gameplatformbackend.account.domain.statistic.Statistic;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;

@Entity
@Getter
@AllArgsConstructor
public class LibraryItem {

    private final LibraryItemId id;
    private final GameId gameId;
    private final PlayerId playerId;
    private final LocalDateTime purchaseTime;
    private String score;
    private String mainImage;
    private String[] screenShots;
    private long playTime;
    private boolean isFavourite;
    private Statistic statistics;

    public void updateScore(String score) { this.score = score; }
    public void addPlayTime(long time) { this.playTime += time; }
    public void toggleFavourite() { this.isFavourite = !this.isFavourite; }
    public void updateStatistics(Statistic stats) { this.statistics = stats; }
}
