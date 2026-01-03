package be.kdg.gameplatformbackend.lobby.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class MatchService {

    private final MatchRepository matchRepository;
    private final LobbyRepository lobbyRepository;

    public MatchService(MatchRepository matchRepository, LobbyRepository lobbyRepository) {
        this.matchRepository = matchRepository;
        this.lobbyRepository = lobbyRepository;
    }

    public Match createMatch(LobbyId lobbyId, PlayerId playerId, UUID gameInstanceId, LocalDateTime startTime) {
        Lobby lobby = lobbyRepository.getLobbyById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        if (!lobby.isPlayerHost(playerId)) {
            throw new IllegalArgumentException("Only lobby host can create a match");
        }

        if (lobby.getState() != LobbyState.IN_PROGRESS) {
            throw new IllegalArgumentException("Lobby must be in progress to create a match");
        }

        if (gameInstanceId == null) {
            throw new IllegalArgumentException("Game instance ID is required to create a match");
        }

        Match match = new Match(
                new MatchId(UUID.randomUUID()),
                lobbyId,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                startTime,
                null
        );

        return matchRepository.saveMatch(match);
    }

    public Optional<Match> getMatchById(MatchId matchId) {
        return matchRepository.getMatchById(matchId);
    }

    public Optional<Match> getMatchByLobbyId(LobbyId lobbyId) {
        return matchRepository.findByLobbyId(lobbyId);
    }

    public Match finishMatch(MatchId matchId) {
        Match match = matchRepository.getMatchById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        match.finishMatch();
        return matchRepository.saveMatch(match);
    }

    public Match cancelMatch(MatchId matchId) {
        Match match = matchRepository.getMatchById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        match.cancelMatch();
        return matchRepository.saveMatch(match);
    }

    public void createMatchWithoutLobby(UUID gameInstanceId, LocalDateTime startTime) {
        if (gameInstanceId == null) {
            throw new IllegalArgumentException("Game instance ID is required to create a match");
        }

        Match match = new Match(
                new MatchId(UUID.randomUUID()),
                null,
                gameInstanceId,
                GameStatus.IN_PROGRESS,
                startTime,
                null
        );

        matchRepository.saveMatch(match);
    }
}
