package be.kdg.gameplatformbackend.account.domain;

import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItemId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;

import java.util.List;
import java.util.Optional;

public interface LibraryItemRepository {

    LibraryItem addLibraryItem(LibraryItem item);

    Optional<LibraryItem> getLibraryItemById(LibraryItemId itemId);

    LibraryItem saveLibraryItem(LibraryItem item);

    List<LibraryItem> findAllByIds(List<LibraryItemId> itemIds);

    List<LibraryItem> findByPlayerId(PlayerId playerId);

    void deleteLibraryItem(LibraryItemId itemId);
    boolean existsByPlayerIdAndGameId(PlayerId playerId, GameId gameId);

}