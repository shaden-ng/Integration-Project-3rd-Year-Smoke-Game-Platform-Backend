package be.kdg.gameplatformbackend.shared.application;

import be.kdg.gameplatformbackend.shared.api.dto.GameDto;
import be.kdg.gameplatformbackend.shared.domain.Game;
import be.kdg.gameplatformbackend.shared.domain.GameId;
import be.kdg.gameplatformbackend.shared.domain.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GameService {
    private final GameRepository dbGames;

    public GameService(GameRepository dbGames) {
        this.dbGames = dbGames;
    }

    public List<Game> getAll(){
        return dbGames.getAll();
    }

    public Game get(GameId gameId) {
        return dbGames.getGameById(gameId).orElseThrow(gameId::)
    }
}
