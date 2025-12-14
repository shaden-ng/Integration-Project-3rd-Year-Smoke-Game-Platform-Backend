package be.kdg.gameplatformbackend.account.application;

import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.domain.BasketRepository;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.account.events.BasketCheckedOut;
import be.kdg.gameplatformbackend.account.events.DomainEvent;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BasketService {
    private final BasketRepository basketRepository;
    private final GameApi gameApi;
    private final LibraryItemService libraryItemService;

    public BasketService(BasketRepository basketRepository, GameApi gameApi, LibraryItemService libraryItemService) {
        this.basketRepository = basketRepository;
        this.gameApi = gameApi;
        this.libraryItemService = libraryItemService;
    }

    public void addToBasket(PlayerId playerId, GameId gameId) {
        List<LibraryItem> items = libraryItemService.getPlayerLibrary(playerId);
        Set<GameId> ownedGames = items.stream().map(LibraryItem::getGameId).collect(Collectors.toSet());
        if(ownedGames.contains(gameId)) throw new BusinessRuleViolation("You already have this game in your library.");

        Basket basket = basketRepository.findByPlayerId(playerId);
        basket.addGame(gameId);
        basketRepository.save(basket);
    }

    public void removeFromBasket(PlayerId playerId, GameId gameId) {
        Basket basket = basketRepository.findByPlayerId(playerId);
        basket.removeGame(gameId);
        basketRepository.save(basket);
    }

    public BasketDto getBasketFromPlayer(PlayerId playerId) {
        Basket basket = basketRepository.findByPlayerId(playerId);
        Set<GameDto> gameDtos = basket.getGameIds().stream()
                .map(gameApi::getGameInfo)
                .map(info -> new GameDto(
                        info.id(),
                        info.name(),
                        info.description(),
                        info.gameServiceUrl(),
                        info.price(),
                        info.minPlayers(),
                        info.maxPlayers(),
                        info.bannerImage(),
                        info.displayImage(),
                        info.screenshots(),
                        info.requirements(),
                        info.features(),
                        info.developer(),
                        info.releaseDate()
                ))
                .collect(Collectors.toSet());
        return new BasketDto(
                basket.getBasketId().id(),
                playerId.id(),
                gameDtos
        );
    }
    public BasketDto getBasketById(BasketId basketId){
        Basket basket = basketRepository.findById(basketId);
        Set<GameDto> gameDtos = basket.getGameIds().stream()
                .map(gameApi::getGameInfo)
                .map(info -> new GameDto(
                        info.id(),
                        info.name(),
                        info.description(),
                        info.gameServiceUrl(),
                        info.price(),
                        info.minPlayers(),
                        info.maxPlayers(),
                        info.bannerImage(),
                        info.displayImage(),
                        info.screenshots(),
                        info.requirements(),
                        info.features(),
                        info.developer(),
                        info.releaseDate()
                ))
                .collect(Collectors.toSet());
        return new BasketDto(
                basket.getBasketId().id(),
                basket.getPlayerId().id(),
                gameDtos
        );
    }

    public void checkout(BasketId basketId) {
        Basket basket = basketRepository.findById(basketId);

        List<DomainEvent> events = basket.checkout();

        basketRepository.save(basket);
        for (DomainEvent event : events) {
            if (event instanceof BasketCheckedOut(PlayerId playerId, List<GameId> purchasedGames)) {
                purchasedGames.forEach(gameId ->
                        libraryItemService.addGameToLibrary(playerId, gameId)
                );
            }
        }
    }
}
