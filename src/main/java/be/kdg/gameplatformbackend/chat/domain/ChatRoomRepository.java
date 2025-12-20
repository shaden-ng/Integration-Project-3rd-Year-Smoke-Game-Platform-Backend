package be.kdg.gameplatformbackend.chat.domain;

import be.kdg.gameplatformbackend.lobby.domain.LobbyId;

import java.util.Optional;

public interface ChatRoomRepository {

    ChatRoom save(ChatRoom chatRoom);
    Optional<ChatRoom> findById(ChatRoomId id);
    Optional<ChatRoom> findByTypeAndLobbyId(ChatRoomType type, LobbyId lobbyId);
    Optional<ChatRoom> findByConversationId(ConversationId conversationId);
    void deleteById(ChatRoomId id);
}