package be.kdg.gameplatformbackend.lobby.api;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.application.*;
import be.kdg.gameplatformbackend.lobby.api.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {

    private final LobbyService lobbyService;
    private final MatchService matchService;

    public LobbyController(LobbyService lobbyService, MatchService matchService) {
        this.lobbyService = lobbyService;
        this.matchService = matchService;
    }

    @PostMapping
    public ResponseEntity<LobbyResponse> createLobby(
            @RequestHeader("X-Player-Id") UUID playerId,
            @RequestBody CreateLobbyRequest request) {

        PlayerId pId = new PlayerId(playerId);
        GameId gId = new GameId(request.gameId());

        Lobby lobby = lobbyService.createLobby(pId, gId);
        LobbyResponse response = LobbyResponse.mapToResponse(lobby);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyResponse> joinLobby(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        Lobby lobby = lobbyService.joinLobby(lId, pId);
        LobbyResponse response = LobbyResponse.mapToResponse(lobby);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<Void> leaveLobby(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        lobbyService.leaveLobby(lId, pId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyResponse> getLobbyDetails(
            @PathVariable UUID lobbyId) {

        LobbyId lId = new LobbyId(lobbyId);
        Lobby lobby = lobbyService.getLobbyDetails(lId);
        LobbyResponse response = LobbyResponse.mapToResponse(lobby);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/available")
    public ResponseEntity<List<LobbyResponse>> getAvailableLobbies(
            @RequestParam(required = false) UUID gameId) {

        GameId gId = gameId != null ? new GameId(gameId) : null;
        List<Lobby> lobbies = lobbyService.getAvailableLobbies(gId);
        List<LobbyResponse> responses = lobbies.stream()
                .map(LobbyResponse::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/player")
    public ResponseEntity<List<LobbyResponse>> getPlayerLobbies(
            @RequestHeader("X-Player-Id") UUID playerId) {

        PlayerId pId = new PlayerId(playerId);
        List<Lobby> lobbies = lobbyService.getPlayerLobbies(pId);
        List<LobbyResponse> responses = lobbies.stream()
                .map(LobbyResponse::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{lobbyId}/ready")
    public ResponseEntity<LobbyResponse> setPlayerReady(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId,
            @RequestBody SetReadyRequest request) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        Lobby lobby = lobbyService.setPlayerReady(lId, pId, request.ready());
        LobbyResponse response = LobbyResponse.mapToResponse(lobby);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{lobbyId}/start")
    public ResponseEntity<LobbyResponse> startGame(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        Lobby lobby = lobbyService.startGame(lId, pId);
        LobbyResponse response = LobbyResponse.mapToResponse(lobby);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{lobbyId}/finish")
    public ResponseEntity<LobbyResponse> finishGame(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        Lobby lobby = lobbyService.finishGame(lId, pId);
        LobbyResponse response = LobbyResponse.mapToResponse(lobby);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{lobbyId}/cancel")
    public ResponseEntity<LobbyResponse> cancelGame(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        Lobby lobby = lobbyService.cancelGame(lId, pId);
        LobbyResponse response = LobbyResponse.mapToResponse(lobby);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{lobbyId}")
    public ResponseEntity<Void> closeLobby(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        lobbyService.closeLobby(lId, pId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{lobbyId}/match")
    public ResponseEntity<MatchResponse> getLobbyMatch(@PathVariable UUID lobbyId) {
        LobbyId lId = new LobbyId(lobbyId);

        Match match = matchService.getMatchByLobbyId(lId)
                .orElseThrow(() -> new IllegalArgumentException("No match found for lobby: " + lobbyId));

        MatchResponse response = MatchResponse.mapToResponse(match);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/player/active")
    public ResponseEntity<LobbyResponse> getPlayerInProgressLobby(
            @RequestHeader("X-Player-Id") UUID playerId) {

        PlayerId pId = new PlayerId(playerId);

        return lobbyService.getPlayerInProgressLobby(pId)
                .map(lobby -> ResponseEntity.ok(LobbyResponse.mapToResponse(lobby)))
                .orElse(ResponseEntity.ok().build());
    }

    @PostMapping("/{lobbyId}/abandon")
    public ResponseEntity<Void> abandonMatch(
            @PathVariable UUID lobbyId,
            @RequestHeader("X-Player-Id") UUID playerId) {

        LobbyId lId = new LobbyId(lobbyId);
        PlayerId pId = new PlayerId(playerId);

        lobbyService.abandonMatch(lId, pId);
        return ResponseEntity.noContent().build();
    }
}