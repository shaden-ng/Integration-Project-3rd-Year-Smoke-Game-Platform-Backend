package be.kdg.gameplatformbackend.chat.infrastructure.message.jpa;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaMessageRepository extends JpaRepository<JpaMessageEntity, UUID> {
    Page<JpaMessageEntity> findByChatRoomIdOrderByTimestampDesc(UUID chatRoomId, Pageable pageable);
    List<JpaMessageEntity> findByChatRoomIdOrderByTimestampAsc(UUID chatRoomId);
    void deleteByChatRoomId(UUID chatRoomId);
}