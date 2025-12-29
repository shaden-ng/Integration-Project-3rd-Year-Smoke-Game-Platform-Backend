package be.kdg.gameplatformbackend.chat.api.dtos;

import java.util.List;
import java.util.UUID;

public record CreateChatroomRequest (UUID lobbyId,List<UUID> participantIds){
}
