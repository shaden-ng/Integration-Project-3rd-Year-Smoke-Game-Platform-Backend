package be.kdg.gameplatformbackend.achievement.domain;

public enum CriteriaType {
    MOVE_COUNT,        // achievement for making X moves
    SPECIFIC_MOVE,     // achievement for specific move
    WIN_COUNT,         // achievement for winning X games
    GAME_COMPLETION,   // achievement for completing X games
    CUSTOM_PATTERN     // custom
}
