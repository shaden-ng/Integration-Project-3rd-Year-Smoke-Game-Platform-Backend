package be.kdg.gameplatformbackend.account.infrastructure.player.jpa;

import be.kdg.gameplatformbackend.account.domain.*;
import be.kdg.gameplatformbackend.account.infrastructure.libraryItem.jpa.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;

@Entity
@Table(name = "players")
@Getter
@AllArgsConstructor
public class JpaPlayerEntity {

    @Id
    private UUID id;

    private String userName;
    private String email;
    private String password;
    private String profilePicture;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "preferences_id")
    private JpaPreferencesEntity preferences;

    private int points;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "player_id")
    private List<JpaLibraryItemEntity> library = new ArrayList<>();

    protected JpaPlayerEntity() {}

    public static JpaPlayerEntity fromDomain(Player player) {
        JpaPlayerEntity entity = new JpaPlayerEntity(
                player.getId().id(),
                player.getUserName(),
                player.getEmail(),
                player.getPassword(),
                player.getProfilePicture(),
                player.getPreferences() != null ? JpaPreferencesEntity.fromDomain(player.getPreferences(), null) : null,
                player.getPoints(),
                new ArrayList<>()
        );

        player.getLibrary().forEach(li -> entity.library.add(JpaLibraryItemEntity.fromDomain(li)));
        return entity;
    }

    public Player toDomain() {
        List<LibraryItem> domainLibrary = new ArrayList<>();
        library.forEach(li -> domainLibrary.add(li.toDomain()));

        Player playerDomain = new Player(
                new PlayerId(id),
                userName,
                email,
                password,
                profilePicture,
                preferences != null ? preferences.toDomain() : null,
                points
        );

        domainLibrary.forEach(playerDomain::addGameToLibrary);

        return playerDomain;
    }
}
