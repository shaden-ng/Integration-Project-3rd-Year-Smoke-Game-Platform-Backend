package be.kdg.gameplatformbackend.achievement;

public record AchievementRegistrationDto(
    String name,
    String description,
    String iconUrl,
    int pointsReward,
    String criteriaType,
    String criteriaConfig,
    boolean requiresProgress
) {

}