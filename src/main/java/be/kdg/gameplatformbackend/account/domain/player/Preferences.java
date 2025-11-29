package be.kdg.gameplatformbackend.account.domain.player;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Preferences(
        boolean favouritesPublic,
        boolean achievementsPublic,
        boolean receiveEmails,
        boolean receiveNotifications
) {

    public Preferences updateFavouritesPublic(boolean value) {
        return new Preferences(value, achievementsPublic, receiveEmails, receiveNotifications);
    }

    public Preferences updateAchievementsPublic(boolean value) {
        return new Preferences(favouritesPublic, value, receiveEmails, receiveNotifications);
    }

    public Preferences updateReceiveEmails(boolean value) {
        return new Preferences(favouritesPublic, achievementsPublic, value, receiveNotifications);
    }

    public Preferences updateReceiveNotifications(boolean value) {
        return new Preferences(favouritesPublic, achievementsPublic, receiveEmails, value);
    }
}
