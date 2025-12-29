package be.kdg.gameplatformbackend.chat.application;

import be.kdg.gameplatformbackend.account.PlayerApi;
import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.account.api.dtos.PlayerInfo;
import be.kdg.gameplatformbackend.chat.domain.*;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import be.kdg.gameplatformbackend.shared.application.exceptions.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ChatService {
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final PlayerApi playerApi;

    public ChatService(ChatRoomRepository chatRoomRepository, MessageRepository messageRepository, PlayerApi playerApi) {
        this.chatRoomRepository = chatRoomRepository;
        this.messageRepository = messageRepository;
        this.playerApi = playerApi;
    }
    
    @Transactional
    public ChatRoom createLobbyChatRoom(LobbyId lobbyId, List<PlayerId> participantIds) {
        logger.info("Creating lobby chat room for lobby {}", lobbyId.id());
        
        var existing = chatRoomRepository.findByTypeAndLobbyId(ChatRoomType.LOBBY, lobbyId);
        if (existing.isPresent()) {
            logger.info("Lobby chat room already exists for lobby {}", lobbyId.id());
            return existing.get();
        }

        ChatRoom chatRoom = ChatRoom.createLobbyChat(lobbyId, participantIds);
        chatRoom = chatRoomRepository.save(chatRoom);
        
        logger.info("Created lobby chat room {} for lobby {}", chatRoom.getId().id(), lobbyId.id());
        return chatRoom;
    }

    @Transactional
    public ChatRoom createMatchChatRoom(LobbyId lobbyId, List<PlayerId> participantIds) {
        logger.info("Creating match chat room for lobby {}", lobbyId.id());
        
        var existing = chatRoomRepository.findByTypeAndLobbyId(ChatRoomType.MATCH, lobbyId);
        if (existing.isPresent()) {
            logger.info("match chat room already exists for lobby {}", lobbyId.id());
            return existing.get();
        }

        ChatRoom chatRoom = ChatRoom.createMatchChat(lobbyId, participantIds);
        chatRoom = chatRoomRepository.save(chatRoom);
        
        logger.info("Created match chat room {} for lobby {}", chatRoom.getId().id(), lobbyId.id());
        return chatRoom;
    }

    @Transactional(readOnly = true)
    public ChatRoom getChatRoomByLobby(ChatRoomType type, LobbyId lobbyId) {
        return chatRoomRepository.findByTypeAndLobbyId(type, lobbyId)
                .orElseThrow(() -> new NotFoundException(
                        "Chat room not found for " + type + " lobby " + lobbyId.id()));
    }

    @Transactional(readOnly = true)
    public ChatRoom getChatRoom(ChatRoomId chatRoomId) {
        return chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new NotFoundException("Chat room not found: " + chatRoomId.id()));
    }

    @Transactional
    public void addParticipant(ChatRoomId chatRoomId, PlayerId playerId) {
        ChatRoom chatRoom = getChatRoom(chatRoomId);
        chatRoom.addParticipant(playerId);
        chatRoomRepository.save(chatRoom);
        logger.info("Added participant {} to chat room {}", playerId.id(), chatRoomId.id());
    }

    @Transactional
    public Message sendMessage(ChatRoomId chatRoomId, PlayerId senderId, String content) {
        ChatRoom chatRoom = getChatRoom(chatRoomId);
        PlayerInfo playerInfo = playerApi.getPlayerInfo(senderId);
        
        if (!chatRoom.canUserSendMessage(senderId)) {
            throw new IllegalStateException(
                    "User " + senderId.id() + " cannot send messages in this chat room");
        }

        Message message = new Message(new MessageId(UUID.randomUUID()),chatRoomId, senderId, playerInfo.userName(), content);
        message = messageRepository.save(message);
        
        logger.info("Message sent in chat room {} by {}", chatRoomId.id(), playerInfo.userName());
        return message;
    }

    @Transactional
    public Message sendSystemMessage(ChatRoomType type, LobbyId lobbyId, String content) {
        ChatRoom chatRoom = getChatRoomByLobby(type, lobbyId);
        return sendSystemMessage(chatRoom.getId(), content);
    }

    @Transactional
    public Message sendSystemMessage(ChatRoomId chatRoomId, String content) {
        Message message = Message.createSystemMessage(new MessageId(UUID.randomUUID()),chatRoomId, content);
        message = messageRepository.save(message);
        logger.info("System message sent in chat room {}: {}", chatRoomId.id(), content);
        return message;
    }

    @Transactional(readOnly = true)
    public Page<Message> getMessages(ChatRoomId chatRoomId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findByChatRoomIdOrderByTimestampDesc(chatRoomId, pageable);
    }

    @Transactional(readOnly = true)
    public List<Message> getAllMessages(ChatRoomId chatRoomId) {
        return messageRepository.findByChatRoomIdOrderByTimestampAsc(chatRoomId);
    }

    @Transactional
    public void closeChatRoom(ChatRoomId chatRoomId) {
        ChatRoom chatRoom = getChatRoom(chatRoomId);
        chatRoom.close();
        chatRoomRepository.save(chatRoom);
        logger.info("Closed chat room {}", chatRoomId.id());
    }

    @Transactional
    public void deleteChatRoom(ChatRoomId chatRoomId) {
        messageRepository.deleteByChatRoomId(chatRoomId);
        chatRoomRepository.deleteById(chatRoomId);
        logger.info("Deleted chat room {} and all its messages", chatRoomId.id());
    }

    @Transactional
    public ChatRoom createPrivateChatRoom(PlayerId player1, PlayerId player2) {
        logger.info("Creating PRIVATE chat room between {} and {}", player1.id(), player2.id());

        ConversationId conversationId = ConversationId.between(player1, player2);
        var existing = chatRoomRepository.findByConversationId(conversationId);
        if (existing.isPresent()) {
            logger.info("PRIVATE chat room already exists between {} and {}", player1.id(), player2.id());
            return existing.get();
        }

        ChatRoom chatRoom = ChatRoom.createPrivateChat(player1, player2);
        chatRoom = chatRoomRepository.save(chatRoom);

        logger.info("Created PRIVATE chat room {} between {} and {}", chatRoom.getId().id(), player1.id(), player2.id());
        return chatRoom;
    }

     @Transactional(readOnly = true)
     public List<ChatRoom> getPrivateChatsForPlayer(PlayerId playerId) {
         return chatRoomRepository.findByTypeAndParticipant(ChatRoomType.PRIVATE, playerId);
     }

    @Transactional(readOnly = true)
    public ChatRoom getPrivateChatBetweenPlayers(PlayerId player1, PlayerId player2) {
        ConversationId conversationId = ConversationId.between(player1, player2);
        return chatRoomRepository.findByConversationId(conversationId)
                .orElseThrow(() -> new NotFoundException(
                        "Private chat not found between " + player1.id() + " and " + player2.id()));
    }
}