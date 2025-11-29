package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.events;

public enum GameEventType {
    GAME_REGISTERED,
    GAME_UNREGISTERED,
    GAME_STARTED,
    GAME_FINISHED
}