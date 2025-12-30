package be.kdg.gameplatformbackend.account.events;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.games.GameId;
import java.util.List;

public record BasketCheckedOut(PlayerId playerId, List<GameId> purchasedGames) implements DomainEvent {}
