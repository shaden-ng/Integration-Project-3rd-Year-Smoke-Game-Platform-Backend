package be.kdg.gameplatformbackend.lobby.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.lobby.api.dto.MatchResponse;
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
    private final PlayerRepository playerRepository;
    private final GameApi gameApi;

    public MatchService(MatchRepository matchRepository, LobbyRepository lobbyRepository, PlayerRepository playerRepository, GameApi gameApi) {
        this.matchRepository = matchRepository;
        this.lobbyRepository = lobbyRepository;
        this.playerRepository = playerRepository;
        this.gameApi = gameApi;
    }

    public Match createMatch(LobbyId lobbyId, PlayerId playerId, UUID gameInstanceId, LocalDateTime startTime) {
        if (matchRepository.existsByLobbyId(lobbyId)) {
            return matchRepository.findByLobbyId(lobbyId)
                    .orElseThrow();
        }

        playerRepository.getPlayerById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Host player not found in database: " + playerId));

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

        matchRepository.saveMatch(match);
        return match;
    }

    public Optional<Match> getMatchById(MatchId matchId) {
        return matchRepository.getMatchById(matchId);
    }

    public Optional<Match> getMatchByLobbyId(LobbyId lobbyId) {
        return matchRepository.findByLobbyId(lobbyId);
    }

    public Optional<Match> getMatchByGameInstanceId(UUID gameInstanceId) {
        return matchRepository.findByGameInstanceId(gameInstanceId);
    }

    public Match finishMatch(MatchId matchId) {
        Match match = matchRepository.getMatchById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        match.finishMatch();
        matchRepository.saveMatch(match);
        return match;
    }

    public Match cancelMatch(MatchId matchId) {
        Match match = matchRepository.getMatchById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        match.cancelMatch();
        matchRepository.saveMatch(match);
        return match;
    }

    public MatchResponse toMatchResponse(Match match) {

        Lobby lobby = lobbyRepository.getLobbyById(match.getLobbyId())
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + match.getLobbyId()));

        var gameInfo = gameApi.getGameInfo(lobby.getGameId());

        return MatchResponse.mapToResponse(match, gameInfo.gameServiceUrl(), gameInfo.isDirectUrl());
    }

}
