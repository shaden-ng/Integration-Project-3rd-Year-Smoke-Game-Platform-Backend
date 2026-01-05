package be.kdg.gameplatformbackend.achievement;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.achievement.application.AchievementService;
import be.kdg.gameplatformbackend.achievement.domain.*;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.games.*;
import be.kdg.gameplatformbackend.notification.application.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AchievementServiceUnitTest {

    @Mock
    private AchievementRepository achievementRepository;

    @Mock
    private PlayerAchievementRepository playerAchievementRepository;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AchievementService achievementService;

    private PlayerId playerId;
    private AchievementId achievementId;
    private Achievement testAchievement;
    private Player testPlayer;
    private GameId gameId;

    @BeforeEach
    void setUp() {
        playerId = new PlayerId(UUID.randomUUID());
        achievementId = new AchievementId(UUID.randomUUID());
        gameId = new GameId(UUID.randomUUID());

        testAchievement = new Achievement(
                achievementId,
                gameId,
                "First Victory",
                "Win your first match",
                "icon.png",
                50,
                AchievementCriteria.winBased(1)
        );

        testPlayer = new Player(
                playerId,
                "TestPlayer",
                "test@example.com",
                "password",
                "profile.png",
                null,
                100
        );
    }

    @Test
    void createAchievement_ShouldCreateAndReturnAchievement() {
        when(achievementRepository.addAchievement(any(Achievement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Achievement result = achievementService.createAchievement(
                "Test Achievement",
                gameId,
                "Description",
                "icon.png",
                25
        );

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Achievement");
        assertThat(result.getPointsReward()).isEqualTo(25);
        verify(achievementRepository).addAchievement(any(Achievement.class));
    }

    @Test
    void getAllAchievements_ShouldReturnAllAchievements() {
        Achievement achievement2 = new Achievement(
                new AchievementId(UUID.randomUUID()),
                gameId,
                "Second Achievement",
                "Description 2",
                "icon2.png",
                30,
                AchievementCriteria.winBased(5)
        );
        List<Achievement> expectedAchievements = Arrays.asList(testAchievement, achievement2);

        when(achievementRepository.findAll()).thenReturn(expectedAchievements);

        List<Achievement> result = achievementService.getAllAchievements();

        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyElementsOf(expectedAchievements);
        verify(achievementRepository).findAll();
    }

    @Test
    void unlockAchievement_ShouldUnlockAndAwardPoints() {
        when(playerRepository.getPlayerById(playerId)).thenReturn(Optional.of(testPlayer));
        when(achievementRepository.getAchievementById(achievementId))
                .thenReturn(Optional.of(testAchievement));
        when(playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievementId))
                .thenReturn(false);
        when(playerAchievementRepository.addPlayerAchievement(any(PlayerAchievement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PlayerAchievement result = achievementService.unlockAchievement(playerId, achievementId, LocalDateTime.now());

        assertThat(result).isNotNull();
        assertThat(result.getPlayerId()).isEqualTo(playerId);
        assertThat(result.getAchievementId()).isEqualTo(achievementId);
        assertThat(testPlayer.getPoints()).isEqualTo(150); // 100 + 50

        verify(playerRepository).savePlayer(testPlayer);
        verify(playerAchievementRepository).addPlayerAchievement(any(PlayerAchievement.class));
        verify(notificationService).createNotification(any(), any(), any(), any(), any());
    }

    @Test
    void unlockAchievement_ShouldThrowException_WhenPlayerNotFound() {
        when(playerRepository.getPlayerById(playerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> achievementService.unlockAchievement(playerId, achievementId, LocalDateTime.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Player not found");

        verify(playerRepository).getPlayerById(playerId);
        verify(achievementRepository, never()).getAchievementById(any());
    }

    @Test
    void unlockAchievement_ShouldThrowException_WhenAchievementNotFound() {
        when(playerRepository.getPlayerById(playerId)).thenReturn(Optional.of(testPlayer));
        when(achievementRepository.getAchievementById(achievementId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> achievementService.unlockAchievement(playerId, achievementId, LocalDateTime.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Achievement not found");

        verify(playerRepository).getPlayerById(playerId);
        verify(achievementRepository).getAchievementById(achievementId);
        verify(playerAchievementRepository, never()).addPlayerAchievement(any());
    }

    @Test
    void unlockAchievement_ShouldThrowException_WhenAlreadyUnlocked() {
        when(playerRepository.getPlayerById(playerId)).thenReturn(Optional.of(testPlayer));
        when(achievementRepository.getAchievementById(achievementId))
                .thenReturn(Optional.of(testAchievement));
        when(playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievementId))
                .thenReturn(true);

        assertThatThrownBy(() -> achievementService.unlockAchievement(playerId, achievementId,LocalDateTime.now()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Player already has this achievement");

        verify(playerAchievementRepository, never()).addPlayerAchievement(any());
    }

    @Test
    void getPlayerAchievements_ShouldReturnPlayerAchievements() {
        PlayerAchievement pa1 = new PlayerAchievement(
                new PlayerAchievementId(UUID.randomUUID()),
                playerId,
                achievementId,
                LocalDateTime.now()
        );
        List<PlayerAchievement> expectedAchievements = List.of(pa1);

        when(playerRepository.getPlayerById(playerId)).thenReturn(Optional.of(testPlayer));
        when(playerAchievementRepository.findByPlayerId(playerId)).thenReturn(expectedAchievements);

        List<PlayerAchievement> result = achievementService.getPlayerAchievements(playerId);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getPlayerId()).isEqualTo(playerId);
        verify(playerAchievementRepository).findByPlayerId(playerId);
    }

    @Test
    void hasPlayerUnlockedAchievement_ShouldReturnTrue_WhenUnlocked() {
        when(playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievementId))
                .thenReturn(true);

        boolean result = achievementService.hasPlayerUnlockedAchievement(playerId, achievementId);

        assertThat(result).isTrue();
        verify(playerAchievementRepository).existsByPlayerIdAndAchievementId(playerId, achievementId);
    }

    @Test
    void hasPlayerUnlockedAchievement_ShouldReturnFalse_WhenNotUnlocked() {
        when(playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievementId))
                .thenReturn(false);

        boolean result = achievementService.hasPlayerUnlockedAchievement(playerId, achievementId);

        assertThat(result).isFalse();
        verify(playerAchievementRepository).existsByPlayerIdAndAchievementId(playerId, achievementId);
    }
}