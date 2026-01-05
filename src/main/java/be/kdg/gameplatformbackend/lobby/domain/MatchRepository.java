package be.kdg.gameplatformbackend.lobby.domain;

import java.util.Optional;
import java.util.UUID;

public interface MatchRepository {

    void saveMatch(Match match);

    Optional<Match> getMatchById(MatchId matchId);

    Optional<Match> findByLobbyId(LobbyId lobbyId);

    Optional<Match> findByGameInstanceId(UUID gameInstanceId);

    void deleteMatch(MatchId matchId);

    boolean existsByLobbyId(LobbyId lobbyId);
}
