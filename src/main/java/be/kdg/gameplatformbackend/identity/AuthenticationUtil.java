package be.kdg.gameplatformbackend.identity;

import be.kdg.gameplatformbackend.account.PlayerId;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.UUID;

public class AuthenticationUtil {

    public static PlayerId getCurrentPlayerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            String subject = jwt.getSubject(); //Keycloak user id
            return new PlayerId(UUID.fromString(subject));
        }

        throw new IllegalStateException("User is not authenticated with JWT");
    }
}