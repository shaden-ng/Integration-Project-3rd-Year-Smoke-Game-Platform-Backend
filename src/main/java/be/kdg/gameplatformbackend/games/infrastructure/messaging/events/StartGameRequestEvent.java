    package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;
    
    import java.util.List;
    import java.util.UUID;
    
    public record StartGameRequestEvent(
            UUID lobbyId,
            UUID catalogGameId,
            List<String> playerNames,
            List<UUID> playerIds,
            List<String> playerTypes
    ) {}