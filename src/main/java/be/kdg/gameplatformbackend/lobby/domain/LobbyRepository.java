package be.kdg.gameplatformbackend.lobby.domain;

import be.kdg.gameplatformbackend.shared.domain.GameId;
import java.util.List;
import java.util.Optional;

public interface LobbyRepository {

    Lobby createLobby(Lobby lobby);

    Optional<Lobby> getLobbyById(LobbyId lobbyId);

    Lobby saveLobby(Lobby lobby);

    List<Lobby> findByState(LobbyState state);

    List<Lobby> findByGameId(GameId gameId);

    void deleteLobby(LobbyId lobbyId);
}
