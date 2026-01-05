package be.kdg.gameplatformbackend.games.infrastructure.jpa;

import be.kdg.gameplatformbackend.games.domain.Game;
import be.kdg.gameplatformbackend.games.GameId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "games")
@Getter
@AllArgsConstructor
public class JpaGameEntity {
    @Id
    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private String url;
    private int minPlayers;
    private int maxPlayers;
    private String bannerImage;
    private String displayImage;

    @ElementCollection
    @CollectionTable(name = "game_screenshots", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "screenshot_url")
    private List<String> screenshots;

    @ElementCollection
    @CollectionTable(name = "game_requirements", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "requirement")
    private List<String> requirements;

    @ElementCollection
    @CollectionTable(name = "game_features", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "feature")
    private List<String> features;

    private String developer;
    private LocalDateTime releaseDate;
    private boolean isDirectUrl;


    protected JpaGameEntity() {
    }

    public static JpaGameEntity fromDomain(Game game) {
        List<String> screenshots = game.getScreenshots() != null ?
                List.of(game.getScreenshots()) : new ArrayList<>();
        List<String> requirements = game.getRequirements() != null ?
                List.of(game.getRequirements()) : new ArrayList<>();
        List<String> features = game.getFeatures() != null ?
                List.of(game.getFeatures()) : new ArrayList<>();

        return new JpaGameEntity(
                game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getPrice(),
                game.getUrl(),
                game.getMinPlayers(),
                game.getMaxPlayers(),
                game.getBannerImage(),
                game.getDisplayImage(),
                screenshots,
                requirements,
                features,
                game.getDeveloper(),
                game.getReleaseDate(),
                game.isDirectUrl()
        );
    }

    public Game toDomain() {
        String[] screenshotsArray = screenshots != null ?
                screenshots.toArray(new String[0]) : new String[0];
        String[] requirementsArray = requirements != null ?
                requirements.toArray(new String[0]) : new String[0];
        String[] featuresArray = features != null ?
                features.toArray(new String[0]) : new String[0];

        return new Game(
                new GameId(id),
                name,
                description,
                price,
                url,
                minPlayers,
                maxPlayers,
                bannerImage,
                displayImage,
                screenshotsArray,
                requirementsArray,
                featuresArray,
                developer,
                releaseDate,
                isDirectUrl
        );
    }
}
