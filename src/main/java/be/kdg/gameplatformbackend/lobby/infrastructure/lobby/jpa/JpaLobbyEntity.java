package be.kdg.gameplatformbackend.lobby.infrastructure.lobby.jpa;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.games.domain.GameId;
import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.infrastructure.lobbyPlayer.jpa.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "lobbies")
@Getter
@AllArgsConstructor
public class JpaLobbyEntity {

    @Id
    private UUID id;

    private UUID gameId;
    private UUID host;
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private LobbyState state;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "lobby_id")
    private List<JpaLobbyPlayerEntity> players;

    protected JpaLobbyEntity() {}

    public static JpaLobbyEntity fromDomain(Lobby lobby) {
        List<JpaLobbyPlayerEntity> playerEntities = lobby.getPlayers().stream()
                .map(player -> JpaLobbyPlayerEntity.fromDomain(player, lobby.getId().id()))
                .toList();

        return new JpaLobbyEntity(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getHost().id(),
                lobby.getCreatedAt(),
                lobby.getState(),
                playerEntities
        );
    }

    public Lobby toDomain() {
        if (players == null) {
            players = new ArrayList<>();
        }

        List<LobbyPlayer> domainPlayers = players.stream()
                .map(JpaLobbyPlayerEntity::toDomain)
                .toList();

        return new Lobby(
                new LobbyId(id),
                new GameId(gameId),
                state,
                new PlayerId(host),
                domainPlayers,
                createdAt
        );
    }}