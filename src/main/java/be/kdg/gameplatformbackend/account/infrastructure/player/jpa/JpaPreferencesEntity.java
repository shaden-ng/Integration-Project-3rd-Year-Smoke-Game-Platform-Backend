package be.kdg.gameplatformbackend.account.infrastructure.player.jpa;

import be.kdg.gameplatformbackend.account.domain.player.Preferences;
import jakarta.persistence.*;

@Entity
@Table(name = "preferences")
public class JpaPreferencesEntity {

    @Id
    @GeneratedValue
    private Long id;

    private boolean favouritesPublic;
    private boolean achievementsPublic;
    private boolean receiveEmails;
    private boolean receiveNotifications;

    protected JpaPreferencesEntity() {}

    public static JpaPreferencesEntity fromDomain(Preferences prefs, JpaPlayerEntity parent) {
        JpaPreferencesEntity entity = new JpaPreferencesEntity();
        entity.favouritesPublic = prefs.favouritesPublic();
        entity.achievementsPublic = prefs.achievementsPublic();
        entity.receiveEmails = prefs.receiveEmails();
        entity.receiveNotifications = prefs.receiveNotifications();
        return entity;
    }

    public Preferences toDomain() {
        return new Preferences(
                favouritesPublic,
                achievementsPublic,
                receiveEmails,
                receiveNotifications
        );
    }
}

