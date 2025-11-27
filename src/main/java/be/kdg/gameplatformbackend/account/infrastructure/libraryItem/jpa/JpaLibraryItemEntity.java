package be.kdg.gameplatformbackend.account.infrastructure.libraryItem.jpa;

import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.infrastructure.player.jpa.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "library_items")
@Getter
@AllArgsConstructor
public class JpaLibraryItemEntity {

    @Id
    private UUID id;
    private UUID gameId;
    private LocalDateTime purchaseTime;
    private String score;
    private long playTime;
    private boolean isFavourite;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "statistic_id")
    private JpaStatisticEntity statistics;

    protected JpaLibraryItemEntity() {}

    public static JpaLibraryItemEntity fromDomain(LibraryItem item) {
        return new JpaLibraryItemEntity(
                item.getId().id(),
                item.getGameId(),
                item.getPurchaseTime(),
                item.getScore(),
                item.getPlayTime(),
                item.isFavourite(),
                item.getStatistics() != null ? JpaStatisticEntity.fromDomain(item.getStatistics(), null) : null
        );
    }

    public LibraryItem toDomain() {
        return new LibraryItem(
                new LibraryItemId(id),
                gameId,
                purchaseTime,
                score,
                playTime,
                isFavourite,
                statistics != null ? statistics.toDomain() : null
        );
    }
}
