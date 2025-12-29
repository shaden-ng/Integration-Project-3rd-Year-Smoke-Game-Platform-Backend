package be.kdg.gameplatformbackend.chat.infrastructure.chatroom;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.*;
import be.kdg.gameplatformbackend.chat.infrastructure.chatroom.jpa.JpaChatRoomEntity;
import be.kdg.gameplatformbackend.chat.infrastructure.chatroom.jpa.JpaChatRoomRepository;
import be.kdg.gameplatformbackend.lobby.domain.LobbyId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbChatRoomRepository implements ChatRoomRepository {

    private final JpaChatRoomRepository jpaRepository;

    public DbChatRoomRepository(JpaChatRoomRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ChatRoom save(ChatRoom chatRoom) {
        JpaChatRoomEntity entity = JpaChatRoomEntity.from(chatRoom);
        JpaChatRoomEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }

    @Override
    public Optional<ChatRoom> findById(ChatRoomId id) {
        return jpaRepository.findById(id.id())
                .map(JpaChatRoomEntity::toDomain);
    }

    @Override
    public Optional<ChatRoom> findByTypeAndLobbyId(ChatRoomType type, LobbyId lobbyId) {
        return jpaRepository.findByTypeAndLobbyId(type, lobbyId.id())
                .map(JpaChatRoomEntity::toDomain);
    }

    @Override
    public Optional<ChatRoom> findByConversationId(ConversationId conversationId) {
        return jpaRepository.findByConversationId(conversationId.id())
                .map(JpaChatRoomEntity::toDomain);
    }

    @Override
    public void deleteById(ChatRoomId id) {
        jpaRepository.deleteById(id.id());
    }

    @Override
    public List<ChatRoom> findByTypeAndParticipant(ChatRoomType type, PlayerId playerId) {
        return jpaRepository.findByTypeAndParticipant(type, playerId.id()).stream()
                .map(JpaChatRoomEntity::toDomain)
                .toList();
    }

}