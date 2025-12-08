package be.kdg.gameplatformbackend.account.infrastructure.libraryItem.jpa;

import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItemId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.account.infrastructure.player.jpa.*;
import be.kdg.gameplatformbackend.games.domain.GameId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "library_items")
@Getter
@AllArgsConstructor
public class JpaLibraryItemEntity {

    @Id
    private UUID id;
    private UUID gameId;
    private UUID playerId;
    private LocalDateTime purchaseTime;
    private String score;
    private String mainImage;

    @ElementCollection
    @CollectionTable(name = "library_item_screenshots", joinColumns = @JoinColumn(name = "library_item_id"))
    @Column(name = "screenshot_url")
    private List<String> screenShots;

    private long playTime;
    private boolean isFavourite;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "statistic_id")
    private JpaStatisticEntity statistics;

    protected JpaLibraryItemEntity() {}

    public static JpaLibraryItemEntity fromDomain(LibraryItem item) {
        List<String> screenshots = item.getScreenShots() != null ?
                List.of(item.getScreenShots()) : new ArrayList<>();

        return new JpaLibraryItemEntity(
                item.getId().id(),
                item.getGameId().id(),
                item.getPlayerId().id(),
                item.getPurchaseTime(),
                item.getScore(),
                item.getMainImage(),
                screenshots,
                item.getPlayTime(),
                item.isFavourite(),
                item.getStatistics() != null ? JpaStatisticEntity.fromDomain(item.getStatistics(), null) : null
        );
    }

    public LibraryItem toDomain() {
        String[] screenshotsArray = screenShots != null ?
                screenShots.toArray(new String[0]) : new String[0];

        return new LibraryItem(
                new LibraryItemId(id),
                new GameId(gameId),
                new PlayerId(playerId),
                purchaseTime,
                score,
                mainImage,
                screenshotsArray,
                playTime,
                isFavourite,
                statistics != null ? statistics.toDomain() : null
        );
    }
}