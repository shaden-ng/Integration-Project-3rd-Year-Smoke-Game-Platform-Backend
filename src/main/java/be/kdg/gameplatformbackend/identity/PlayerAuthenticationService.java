package be.kdg.gameplatformbackend.identity;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.domain.PlayerRepository;
import be.kdg.gameplatformbackend.account.domain.player.Player;
import be.kdg.gameplatformbackend.account.domain.player.Preferences;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PlayerAuthenticationService {

    private final PlayerRepository playerRepository;

    public PlayerAuthenticationService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public Player getOrCreatePlayer(Jwt jwt) {
        // Extract info from JWT
        String keycloakUserId = jwt.getSubject(); // Keycloak user ID
        UUID playerId = UUID.fromString(keycloakUserId);

        return playerRepository.getPlayerById(new PlayerId(playerId))
                .orElseGet(() -> createPlayerFromJwt(jwt, playerId));
    }

    private Player createPlayerFromJwt(Jwt jwt, UUID userId) {
        // Extract info  from JWT
        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");
        String givenName = jwt.getClaimAsString("given_name");
        String familyName = jwt.getClaimAsString("family_name");

        String displayName = username != null ? username :
                (givenName != null ? givenName : email);

        String defaultProfilePic = "https://api.dicebear.com/7.x/avataaars/svg?seed=1" + userId;

        Preferences defaultPreferences = new Preferences(
                true,
                true,
                true,
                true
        );

        Player newPlayer = new Player(
                new PlayerId(userId),
                displayName,
                email,
                null, //via keycloak
                defaultProfilePic,
                defaultPreferences,
                0
        );

        return playerRepository.addPlayer(newPlayer);
    }
}