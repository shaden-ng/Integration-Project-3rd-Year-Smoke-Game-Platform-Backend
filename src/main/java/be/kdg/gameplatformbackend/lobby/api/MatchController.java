package be.kdg.gameplatformbackend.lobby.api;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.application.*;
import be.kdg.gameplatformbackend.lobby.api.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping
    public ResponseEntity<MatchResponse> createMatch(
            @RequestParam UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId,
            @RequestParam UUID gameInstanceId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        Match match = matchService.createMatch(lId, pId, gameInstanceId, java.time.LocalDateTime.now());
        MatchResponse response = MatchResponse.mapToResponse(match);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchResponse> getMatch(
            @PathVariable UUID matchId) {

        MatchId mId = new MatchId(matchId);
        Match match = matchService.getMatchById(mId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + mId));

        MatchResponse response = MatchResponse.mapToResponse(match);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{matchId}/finish")
    public ResponseEntity<MatchResponse> finishMatch(
            @PathVariable UUID matchId) {

        MatchId mId = new MatchId(matchId);
        Match match = matchService.finishMatch(mId);
        MatchResponse response = MatchResponse.mapToResponse(match);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{matchId}/cancel")
    public ResponseEntity<MatchResponse> cancelMatch(
            @PathVariable UUID matchId) {

        MatchId mId = new MatchId(matchId);
        Match match = matchService.cancelMatch(mId);
        MatchResponse response = MatchResponse.mapToResponse(match);

        return ResponseEntity.ok(response);
    }



}