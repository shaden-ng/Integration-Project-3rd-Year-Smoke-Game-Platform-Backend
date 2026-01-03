package be.kdg.gameplatformbackend.lobby.infrastructure.match.jpa;

import be.kdg.gameplatformbackend.lobby.domain.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "matches")
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class JpaMatchEntity {

    @Id
    private UUID id;

    private UUID lobbyId;

    @Column(nullable = false)
    private UUID gameInstanceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameStatus status;

    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    public static JpaMatchEntity fromDomain(Match match) {
        return new JpaMatchEntity(
                match.getId().id(),
                match.getLobbyId() != null ? match.getLobbyId().id() : null,
                match.getGameInstanceId(),
                match.getStatus(),
                match.getStartTime(),
                match.getEndTime()
        );
    }

    public Match toDomain() {
        return new Match(
                new MatchId(id),
                lobbyId != null ? new LobbyId(lobbyId) : null,
                gameInstanceId,
                status,
                startTime,
                endTime
        );
    }
}