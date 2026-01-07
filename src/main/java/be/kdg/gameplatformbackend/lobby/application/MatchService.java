package be.kdg.gameplatformbackend.lobby.application;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.lobby.api.dto.MatchResponse;
import be.kdg.gameplatformbackend.games.GameApi;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.AnalyticsEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final AnalyticsEventPublisher analyticsEventPublisher;
    private static final Logger logger = LoggerFactory.getLogger(MatchService.class);

    public MatchService(MatchRepository matchRepository, LobbyRepository lobbyRepository, PlayerRepository playerRepository, GameApi gameApi, , AnalyticsEventPublisher analyticsEventPublisher) {
        this.matchRepository = matchRepository;
        this.lobbyRepository = lobbyRepository;
        this.gameApi = gameApi;
        this.analyticsEventPublisher = analyticsEventPublisher;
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

        // Analytics: publish game finished event
        try {
            if (match.getLobbyId() != null) {
                Lobby lobby = lobbyRepository.getLobbyById(match.getLobbyId()).orElse(null);
                if (lobby != null) {
                    var gameInfo = gameApi.getGameInfo(lobby.getGameId());
                    var playerIds = lobby.getPlayers().stream()
                            .map(player -> player.getPlayerId().id())
                            .toList();

                    long gameDurationSeconds = java.time.temporal.ChronoUnit.SECONDS.between(
                            match.getStartTime(),
                            match.getEndTime() != null ? match.getEndTime() : LocalDateTime.now()
                    );

                    analyticsEventPublisher.publishGameFinished(
                            lobby.getGameId().id(),        // UUID gameId
                            gameInfo.name(),               // String gameName
                            lobby.getId().id(),            // UUID lobbyId
                            match.getId().id(),            // UUID matchId
                            playerIds,                     // List<UUID> playerIds
                            gameDurationSeconds,           // long gameDurationSeconds
                            "COMPLETED",                   // String completionReason
                            null,                          // UUID winnerId (not tracked)
                            java.util.List.of(),           // List<String> playerScores (empty for now)
                            false,                         // boolean wasAbandoned
                            match.getStartTime()          // LocalDateTime gameStartedAt
                    );
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to publish game.finished analytics event for match {}: {}", matchId.id(), e.getMessage());
        }

        return match;
    }

    public Match cancelMatch(MatchId matchId) {
        Match match = matchRepository.getMatchById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        match.cancelMatch();
        matchRepository.saveMatch(match);

        // Analytics: publish game finished event (cancelled)
        try {
            if (match.getLobbyId() != null) {
                Lobby lobby = lobbyRepository.getLobbyById(match.getLobbyId()).orElse(null);
                if (lobby != null) {
                    var gameInfo = gameApi.getGameInfo(lobby.getGameId());
                    var playerIds = lobby.getPlayers().stream()
                            .map(player -> player.getPlayerId().id())
                            .toList();

                    long gameDurationSeconds = java.time.temporal.ChronoUnit.SECONDS.between(
                            match.getStartTime(),
                            LocalDateTime.now()
                    );

                    analyticsEventPublisher.publishGameFinished(
                            lobby.getGameId().id(),        // UUID gameId
                            gameInfo.name(),               // String gameName
                            lobby.getId().id(),            // UUID lobbyId
                            match.getId().id(),            // UUID matchId
                            playerIds,                     // List<UUID> playerIds
                            gameDurationSeconds,           // long gameDurationSeconds
                            "CANCELLED",                   // String completionReason
                            null,                          // UUID winnerId (not applicable)
                            java.util.List.of(),           // List<String> playerScores (empty)
                            true,                          // boolean wasAbandoned
                            match.getStartTime()          // LocalDateTime gameStartedAt
                    );
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to publish game.finished analytics event for cancelled match {}: {}", matchId.id(), e.getMessage());
        }

        return match;
    }

    public MatchResponse toMatchResponse(Match match) {

        Lobby lobby = lobbyRepository.getLobbyById(match.getLobbyId())
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + match.getLobbyId()));

        var gameInfo = gameApi.getGameInfo(lobby.getGameId());

        return MatchResponse.mapToResponse(match, gameInfo.gameServiceUrl(), gameInfo.isDirectUrl());
    }

}
