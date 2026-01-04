package be.kdg.gameplatformbackend.lobby.infrastructure.lobbyPlayer.jpa;

import be.kdg.gameplatformbackend.lobby.domain.LobbyPlayer;
import be.kdg.gameplatformbackend.lobby.domain.PlayerType;
import be.kdg.gameplatformbackend.account.PlayerId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.UUID;

@Entity
@Table(name = "lobby_players")
@Getter
@AllArgsConstructor
public class JpaLobbyPlayerEntity {

    @Id
    private UUID playerId;

    @Column(name = "lobby_id")
    private UUID lobbyId;

    private String userName;
    private String profilePicture;

    @Enumerated(EnumType.STRING)
    private PlayerType playerType;

    private boolean isReady;

    protected JpaLobbyPlayerEntity() {}

    public static JpaLobbyPlayerEntity fromDomain(LobbyPlayer player, UUID lobbyId) {
        return new JpaLobbyPlayerEntity(
                player.getPlayerId().id(),
                lobbyId,
                player.getUserName(),
                player.getProfilePicture(),
                player.getPlayerType(),
                player.isReady()
        );
    }

    public LobbyPlayer toDomain() {
        return new LobbyPlayer(
                new PlayerId(playerId),
                userName,
                profilePicture,
                playerType != null ? playerType : PlayerType.HUMAN,
                isReady
        );
    }
}