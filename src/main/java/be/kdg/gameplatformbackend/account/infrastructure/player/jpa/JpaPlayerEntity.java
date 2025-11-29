package be.kdg.gameplatformbackend.account.infrastructure.player.jpa;

import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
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

    protected JpaPlayerEntity() {}

    public static JpaPlayerEntity fromDomain(Player player) {
        return new JpaPlayerEntity(
                player.getId().id(),
                player.getUserName(),
                player.getEmail(),
                player.getPassword(),
                player.getProfilePicture(),
                player.getPreferences() != null ? JpaPreferencesEntity.fromDomain(player.getPreferences(), null) : null,
                player.getPoints()
        );
    }

    public Player toDomain() {
        return new Player(
                new PlayerId(id),
                userName,
                email,
                password,
                profilePicture,
                preferences != null ? preferences.toDomain() : null,
                points
        );
    }
}