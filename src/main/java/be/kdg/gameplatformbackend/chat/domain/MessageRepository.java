package be.kdg.gameplatformbackend.chat.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MessageRepository {
    Message save(Message message);
    Page<Message> findByChatRoomIdOrderByTimestampDesc(ChatRoomId chatRoomId, Pageable pageable);
    List<Message> findByChatRoomIdOrderByTimestampAsc(ChatRoomId chatRoomId);
    void deleteByChatRoomId(ChatRoomId chatRoomId);
}