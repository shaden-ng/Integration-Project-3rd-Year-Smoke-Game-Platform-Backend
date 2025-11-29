package be.kdg.gameplatformbackend.account.api.dtos;


import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;

import java.util.UUID;

public record LibraryItemResponse(
        UUID id,
        UUID gameId,
        UUID playerId,
        java.time.LocalDateTime purchaseTime,
        String score,
        long playTime,
        boolean isFavourite
) {
    public static LibraryItemResponse mapToResponse(LibraryItem item) {
        return new LibraryItemResponse(
                item.getId().id(),
                item.getGameId().id(),
                item.getPlayerId().id(),
                item.getPurchaseTime(),
                item.getScore(),
                item.getPlayTime(),
                item.isFavourite()
        );
    }
}