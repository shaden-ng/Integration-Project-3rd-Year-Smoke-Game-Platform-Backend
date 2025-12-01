package be.kdg.gameplatformbackend.account.events;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import java.util.List;

public record BasketCheckedOut(PlayerId playerId, List<GameId> purchasedGames) implements DomainEvent {}
