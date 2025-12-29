package be.kdg.gameplatformbackend.chat.infrastructure.chatroom.jpa;

import be.kdg.gameplatformbackend.chat.domain.ChatRoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaChatRoomRepository extends JpaRepository<JpaChatRoomEntity, UUID> {

    Optional<JpaChatRoomEntity> findByTypeAndLobbyId(ChatRoomType type, UUID lobbyId);
    Optional<JpaChatRoomEntity> findByConversationId(UUID conversationId);

    @Query("SELECT DISTINCT c FROM JpaChatRoomEntity c JOIN c.participants p WHERE c.type = :type AND p.playerId = :playerId AND p.leftAt IS NULL")
    List<JpaChatRoomEntity> findByTypeAndParticipant(@Param("type") ChatRoomType type, @Param("playerId") UUID playerId);

}

