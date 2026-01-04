package be.kdg.gameplatformbackend.achievement.domain;

public enum CriteriaType {
    MOVE_COUNT,        // Achievement for making X moves (e.g., "Make 100 moves")
    SPECIFIC_MOVE,     // Achievement for specific move (e.g., "Make first move")
    WIN_COUNT,         // Achievement for winning X games (evaluated on GameFinished)
    GAME_COMPLETION,   // Achievement for completing X games
    CUSTOM_PATTERN     // Custom JSON pattern matching (advanced use cases)
}
