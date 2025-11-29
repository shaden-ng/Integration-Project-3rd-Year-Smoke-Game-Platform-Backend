package be.kdg.gameplatformbackend.account.infrastructure.player.jpa;

import be.kdg.gameplatformbackend.account.domain.statistic.Statistic;
import be.kdg.gameplatformbackend.account.infrastructure.libraryItem.jpa.*;
import jakarta.persistence.*;

@Entity
@Table(name = "statistics")
public class JpaStatisticEntity {

    @Id
    @GeneratedValue
    private Long id;

    private int gamesPlayed;
    private int gamesWon;
    private int gamesLost;

    protected JpaStatisticEntity() {}

    public static JpaStatisticEntity fromDomain(Statistic stat, JpaLibraryItemEntity parent) {
        JpaStatisticEntity entity = new JpaStatisticEntity();
        entity.gamesPlayed = stat.getGamesPlayed();
        entity.gamesWon = stat.getGamesWon();
        entity.gamesLost = stat.getGamesLost();
        return entity;
    }

    public Statistic toDomain() {
        return new Statistic(null, null, gamesPlayed, gamesWon, gamesLost);
    }
}

