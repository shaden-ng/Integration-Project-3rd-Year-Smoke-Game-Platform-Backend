package be.kdg.gameplatformbackend.account.application;

import be.kdg.gameplatformbackend.account.api.dtos.BasketDto;
import be.kdg.gameplatformbackend.account.domain.BasketRepository;
import be.kdg.gameplatformbackend.account.domain.library.LibraryItem;
import be.kdg.gameplatformbackend.account.domain.player.Basket;
import be.kdg.gameplatformbackend.account.domain.player.BasketId;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.events.BasketCheckedOut;
import be.kdg.gameplatformbackend.account.events.DomainEvent;
import be.kdg.gameplatformbackend.games.api.dto.GameDto;
import be.kdg.gameplatformbackend.games.GameId;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.shared.application.exceptions.BusinessRuleViolation;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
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

        Basket basket = basketRepository.findByPlayerId(playerId).orElseGet(() -> new Basket(
                new BasketId(UUID.randomUUID()),
                playerId,
                new HashSet<>()
        ));

        basket.addGame(gameId);
        basketRepository.save(basket);
    }

    public void removeFromBasket(PlayerId playerId, GameId gameId) {
        Basket basket = basketRepository.findByPlayerId(playerId).orElseThrow(() -> new NotFoundException("Could not find basket for player with id: "+playerId.id()));
        basket.removeGame(gameId);
        basketRepository.save(basket);
    }

    public BasketDto getBasketFromPlayer(PlayerId playerId) {
        Optional<Basket> optionalBasket = basketRepository.findByPlayerId(playerId);

        Basket basket;
        if (optionalBasket.isPresent()) {
            basket = optionalBasket.get();
        } else {
            basket = new Basket(
                    new BasketId(UUID.randomUUID()),
                    playerId,
                    new HashSet<>()
            );
            basketRepository.save(basket);
        }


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
                        info.releaseDate(),
                        info.isDirectUrl()
                ))
                .collect(Collectors.toSet());
        return new BasketDto(
                basket.getBasketId().id(),
                playerId.id(),
                gameDtos
        );
    }
    public BasketDto getBasketById(BasketId basketId){
        Basket basket = basketRepository.findById(basketId)
                .orElseThrow(() -> new NotFoundException(
                        "Basket not found with id: " + basketId.id()
                ));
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
                        info.releaseDate(),
                        info.isDirectUrl()
                ))
                .collect(Collectors.toSet());
        return new BasketDto(
                basket.getBasketId().id(),
                basket.getPlayerId().id(),
                gameDtos
        );
    }

    public void checkout(BasketId basketId) {
        Basket basket = basketRepository.findById(basketId).orElseThrow(() -> new NotFoundException("Could not find basket with id: "+basketId.id()));
        if (basket.getGameIds().isEmpty()) {
            return;
        }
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
