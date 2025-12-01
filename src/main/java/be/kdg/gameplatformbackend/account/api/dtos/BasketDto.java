package be.kdg.gameplatformbackend.account.api.dtos;

import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;

import java.util.Set;
import java.util.UUID;

public record BasketDto(
        UUID basketId,
        UUID playerId,
        Set<GameDto> games
) {

}
