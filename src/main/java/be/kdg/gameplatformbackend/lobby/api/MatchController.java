package be.kdg.gameplatformbackend.lobby.api;

import be.kdg.gameplatformbackend.account.domain.PlayerId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.application.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;
    private final LobbyService lobbyService;

    public MatchController(MatchService matchService, LobbyService lobbyService) {
        this.matchService = matchService;
        this.lobbyService = lobbyService;
    }

    @PostMapping
    public ResponseEntity<MatchResponse> createMatch(
            @RequestParam UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        Match match = matchService.createMatch(lId, pId);
        MatchResponse response = mapToResponse(match);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchResponse> getMatch(
            @PathVariable UUID matchId) {

        MatchId mId = new MatchId(matchId);
        Match match = matchService.getMatchById(mId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + mId));

        MatchResponse response = mapToResponse(match);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{matchId}/finish")
    public ResponseEntity<MatchResponse> finishMatch(
            @PathVariable UUID matchId) {

        MatchId mId = new MatchId(matchId);
        Match match = matchService.finishMatch(mId);
        MatchResponse response = mapToResponse(match);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{matchId}/cancel")
    public ResponseEntity<MatchResponse> cancelMatch(
            @PathVariable UUID matchId) {

        MatchId mId = new MatchId(matchId);
        Match match = matchService.cancelMatch(mId);
        MatchResponse response = mapToResponse(match);

        return ResponseEntity.ok(response);
    }

    private MatchResponse mapToResponse(Match match) {
        return new MatchResponse(
                match.getId().id(),
                match.getLobbyId().id(),
                match.getStatus(),
                match.getStartTime(),
                match.getEndTime(),
                match.getPlayTime()
        );
    }

    // DTOs
    record MatchResponse(
            UUID id,
            UUID lobbyId,
            GameStatus status,
            LocalDateTime startTime,
            LocalDateTime endTime,
            long playTimeInSeconds
    ) {}
}