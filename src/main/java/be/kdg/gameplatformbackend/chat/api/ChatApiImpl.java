package be.kdg.gameplatformbackend.chat.api;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.ChatApi;
import be.kdg.gameplatformbackend.chat.ChatInfo;
import be.kdg.gameplatformbackend.chat.application.ChatService;
import be.kdg.gameplatformbackend.chat.domain.ChatRoom;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomType;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChatApiImpl implements ChatApi {
    private final ChatService chatService;

    public ChatApiImpl(ChatService chatService) {
        this.chatService = chatService;
    }

    @Override
    public ChatRoomId createLobbyChatRoom(LobbyId lobbyId, List<PlayerId> participantIds) {
        ChatRoom chatRoom = chatService.createLobbyChatRoom(lobbyId, participantIds);
        return chatRoom.getId();
    }

    @Override
    public ChatRoomId createMatchChatRoom(LobbyId lobbyId, List<PlayerId> participantIds) {
        ChatRoom chatRoom = chatService.createMatchChatRoom(lobbyId, participantIds);
        return chatRoom.getId();
    }

    @Override
    public ChatInfo getChatRoomByLobbyId(LobbyId lobbyId) {
        ChatRoom chatRoom = chatService.getChatRoomByLobby(ChatRoomType.LOBBY, lobbyId);
        return ChatInfo.from(chatRoom);
    }

    @Override
    public void sendSystemMessage(LobbyId lobbyId, String content) {
        chatService.sendSystemMessage(ChatRoomType.LOBBY, lobbyId, content);
    }

    @Override
    public void closeChatRoom(ChatRoomId chatRoomId) {
        chatService.closeChatRoom(chatRoomId);
    }

    @Override
    public void closeMatchChatRoom(LobbyId lobbyId) {
        ChatRoom chatRoom = chatService.getChatRoomByLobby(ChatRoomType.MATCH, lobbyId);
        chatService.closeChatRoom(chatRoom.getId());
    }

    @Override
    public void addParticipant(ChatRoomId chatRoomId, PlayerId playerId) {
        chatService.addParticipant(chatRoomId, playerId);
    }
}
