package be.kdg.gameplatformbackend.chat.infrastructure.message;

import be.kdg.gameplatformbackend.chat.domain.ChatRoomId;
import be.kdg.gameplatformbackend.chat.domain.Message;
import be.kdg.gameplatformbackend.chat.domain.MessageRepository;
import be.kdg.gameplatformbackend.chat.infrastructure.message.jpa.JpaMessageEntity;
import be.kdg.gameplatformbackend.chat.infrastructure.message.jpa.JpaMessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DbMessageRepository implements MessageRepository {
    private final JpaMessageRepository jpaRepository;

    public DbMessageRepository(JpaMessageRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Message save(Message message) {
        JpaMessageEntity entity = JpaMessageEntity.from(message);
        JpaMessageEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }

    @Override
    public Page<Message> findByChatRoomIdOrderByTimestampDesc(ChatRoomId chatRoomId, Pageable pageable) {
        return jpaRepository.findByChatRoomIdOrderByTimestampDesc(chatRoomId.id(), pageable)
                .map(JpaMessageEntity::toDomain);
    }

    @Override
    public List<Message> findByChatRoomIdOrderByTimestampAsc(ChatRoomId chatRoomId) {
        return jpaRepository.findByChatRoomIdOrderByTimestampAsc(chatRoomId.id())
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteByChatRoomId(ChatRoomId chatRoomId) {
        jpaRepository.deleteByChatRoomId(chatRoomId.id());
    }
}