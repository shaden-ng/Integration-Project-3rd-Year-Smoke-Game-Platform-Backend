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
        boolean isFavourite,
        String gameName,
        String mainImage,
        String[] screenShots
) {

    public static LibraryItemResponse mapToResponse(LibraryItem item, String gameName) {
        return new LibraryItemResponse(
                item.getId().id(),
                item.getGameId().id(),
                item.getPlayerId().id(),
                item.getPurchaseTime(),
                item.getScore(),
                item.getPlayTime(),
                item.isFavourite(),
                gameName,
                item.getMainImage(),
                item.getScreenShots()
        );
    }

    public static LibraryItemResponse mapToResponse(LibraryItem item) {
        return mapToResponse(item, "Unknown");
    }
}