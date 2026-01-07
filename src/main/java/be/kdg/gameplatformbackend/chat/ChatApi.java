package be.kdg.gameplatformbackend.chat;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;

import java.util.List;

public interface ChatApi {
    void createLobbyChatRoom(LobbyId lobbyId, List<PlayerId> participantIds);
    void createMatchChatRoom(LobbyId lobbyId, List<PlayerId> participantIds);
    ChatInfo getChatRoomByLobbyId(LobbyId lobbyId);

    void sendSystemMessage(LobbyId lobbyId, String content);
    void closeChatRoom(ChatRoomId chatRoomId);
    void closeMatchChatRoom(LobbyId lobbyId);
    void addParticipant(ChatRoomId chatRoomId, PlayerId playerId);
}
