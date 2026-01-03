package be.kdg.gameplatformbackend.lobby.infrastructure.match;

import be.kdg.gameplatformbackend.lobby.domain.*;
import be.kdg.gameplatformbackend.lobby.infrastructure.match.jpa.*;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Repository
public class DbMatchRepository implements MatchRepository {

    private static final Logger logger = LoggerFactory.getLogger(DbMatchRepository.class);
    private final JpaMatchRepository jpaRepository;

    public DbMatchRepository(JpaMatchRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
        logger.info("DbMatchRepository initialized");
    }

    @Override
    public void saveMatch(Match match) {
        logger.debug("Saving match: {}", match.getId().id());
        JpaMatchEntity entity = JpaMatchEntity.fromDomain(match);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Match> getMatchById(MatchId matchId) {
        logger.debug("Getting match by id: {}", matchId.id());
        return jpaRepository.findById(matchId.id())
                .map(JpaMatchEntity::toDomain);
    }

    @Override
    public List<Match> findAllByLobbyId(LobbyId lobbyId) {
        logger.debug("Finding matches by lobby id: {}", lobbyId.id());
        return jpaRepository.findAllByLobbyId(lobbyId.id()).stream()
                .map(JpaMatchEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Match> findByLobbyId(LobbyId lobbyId) {
        logger.debug("Finding match by lobby id: {}", lobbyId.id());
        return jpaRepository.findByLobbyId(lobbyId.id())
                .map(JpaMatchEntity::toDomain);
    }

    @Override
    public void deleteMatch(MatchId matchId) {
        logger.debug("Deleting match: {}", matchId.id());
        jpaRepository.deleteById(matchId.id());
    }

    @Override
    public boolean existsByLobbyId(LobbyId lobbyId) {
        logger.debug("Checking existence of match for lobby: {}", lobbyId.id());
        return jpaRepository.findByLobbyId(lobbyId.id()).isPresent();
    }
}
