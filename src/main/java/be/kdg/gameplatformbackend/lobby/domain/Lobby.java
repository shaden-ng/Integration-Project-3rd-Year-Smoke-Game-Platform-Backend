package be.kdg.gameplatformbackend.lobby.domain;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.games.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import java.time.LocalDateTime;
import java.util.*;

@AggregateRoot
@Getter
public class Lobby {

    private final LobbyId id;
    private final GameId gameId;
    private LobbyState state;
    private PlayerId host;
    private final List<LobbyPlayer> players;
    private final LocalDateTime createdAt;

    public Lobby(LobbyId id, GameId gameId, LobbyState state, PlayerId host, List<LobbyPlayer> players, LocalDateTime createdAt) {
        this.id = id;
        this.gameId = gameId;
        this.state = state;
        this.host = host;
        this.players = new ArrayList<>(players);
        this.createdAt = createdAt;
    }

    public Lobby(LobbyId id, GameId gameId, PlayerId host, String hostUserName, String hostProfilePicture) {
        this.id = id;
        this.gameId = gameId;
        this.state = LobbyState.WAITING;
        this.host = host;
        this.players = new ArrayList<>();
        this.createdAt = LocalDateTime.now();

        LobbyPlayer hostPlayer = new LobbyPlayer(host, hostUserName, hostProfilePicture, PlayerType.HUMAN, false);
        this.players.add(hostPlayer);
    }

    public void addPlayer(PlayerId playerId, String userName, String profilePicture) {
        if (players.stream().anyMatch(p -> p.getPlayerId().equals(playerId))) {
            throw new IllegalArgumentException("Player already in lobby");
        }

        LobbyPlayer newPlayer = new LobbyPlayer(playerId, userName, profilePicture, PlayerType.HUMAN, false);
        players.add(newPlayer);
    }

    public void removePlayer(PlayerId playerId) {
        players.removeIf(p -> p.getPlayerId().equals(playerId));
    }

    public Optional<LobbyPlayer> getPlayer(PlayerId playerId) {
        return players.stream()
                .filter(p -> p.getPlayerId().equals(playerId))
                .findFirst();
    }

    public void setPlayerReady(PlayerId playerId, boolean ready) {
        getPlayer(playerId).ifPresent(player -> player.setReady(ready));
    }

    public boolean allPlayersReady() {
        return !players.isEmpty() && players.stream().allMatch(LobbyPlayer::isReady);
    }

    public boolean isPlayerHost(PlayerId playerId) {
        return host.equals(playerId);
    }

    public void startGame() {
        if (state != LobbyState.WAITING) {
            throw new IllegalArgumentException("Lobby is not in waiting state");
        }
        this.state = LobbyState.IN_PROGRESS;
    }

    public void finishGame() {
        if (state != LobbyState.IN_PROGRESS) {
            throw new IllegalArgumentException("Lobby is not in progress");
        }
        this.state = LobbyState.FINISHED;
    }

    public void cancelGame() {
        if (state == LobbyState.FINISHED) {
            throw new IllegalArgumentException("Cannot cancel a finished game");
        }
        this.state = LobbyState.CANCELLED;
    }

    public void changeHost(PlayerId newHostId) {
        if (players.stream().noneMatch(p -> p.getPlayerId().equals(newHostId))) {
            throw new IllegalArgumentException("The new host must be a player in the lobby!");
        }
        this.host = newHostId;
    }

    public void fillWithAiPlayers(int minPlayers, int maxPlayers) {
        long currentHumanPlayers = players.stream()
                .filter(p -> p.getPlayerType() == PlayerType.HUMAN)
                .count();

        int targetPlayerCount = Math.max((int) currentHumanPlayers, minPlayers);
        targetPlayerCount = Math.min(targetPlayerCount, maxPlayers);

        int aiPlayersToAdd = targetPlayerCount - players.size();

        String[] aiNames = {"Botzilla", "CyberKnight", "PixelPanda", "RoboRanger", "AlphaAI", "NeoBot", "QuantumQ"};
        String[] aiAvatars = {"https://upload.wikimedia.org/wikipedia/en/4/41/Nightwing_Infobox.jpg", "https://cdn11.bigcommerce.com/s-ydriczk/images/stencil/1500x1500/products/89093/93728/DC-Comics-Batman-Caped-Crusader-official-cardboard-cutout-buy-now-at-starstills__04189.1582849820.jpg?c=2",
                "https://upload.wikimedia.org/wikipedia/en/thumb/8/86/Avatar_Aang.png/250px-Avatar_Aang.png", "https://i.ytimg.com/vi/4wBkavpgIew/maxresdefault.jpg"};

        Random random = new Random();

        for (int i = 0; i < aiPlayersToAdd; i++) {
            PlayerId aiPlayerId = new PlayerId(UUID.randomUUID());

            String aiPlayerName = aiNames[random.nextInt(aiNames.length)] + "_" + (random.nextInt(1000));

            String aiProfilePicture = aiAvatars[random.nextInt(aiAvatars.length)];

            LobbyPlayer aiPlayer = new LobbyPlayer(
                    aiPlayerId,
                    aiPlayerName,
                    aiProfilePicture,
                    PlayerType.AI,
                    true
            );
            players.add(aiPlayer);
        }
    }
}