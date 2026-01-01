package be.kdg.gameplatformbackend.lobby.domain;

import java.util.List;
import java.util.Optional;

public interface MatchRepository {

    void saveMatch(Match match);

    Optional<Match> getMatchById(MatchId matchId);

    List<Match> findAllByLobbyId(LobbyId lobbyId);

    Optional<Match> findByLobbyId(LobbyId lobbyId);

    void deleteMatch(MatchId matchId);

    boolean existsByLobbyId(LobbyId lobbyId);
}
