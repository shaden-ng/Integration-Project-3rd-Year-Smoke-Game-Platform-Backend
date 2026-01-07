package be.kdg.gameplatformbackend.account.domain;

import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItemId;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.games.GameId;

import java.util.List;
import java.util.Optional;

public interface LibraryItemRepository {

    LibraryItem addLibraryItem(LibraryItem item);

    Optional<LibraryItem> getLibraryItemById(LibraryItemId itemId);

    LibraryItem saveLibraryItem(LibraryItem item);

    List<LibraryItem> findByPlayerId(PlayerId playerId);

    boolean existsByPlayerIdAndGameId(PlayerId playerId, GameId gameId);

}