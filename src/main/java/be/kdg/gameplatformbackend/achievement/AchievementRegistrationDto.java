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
    public AchievementRegistrationDto(String name, String description, String iconUrl, int pointsReward) {
        this(name, description, iconUrl, pointsReward, "WIN_COUNT", "{\"targetWinCount\": 1}", true);
    }
}