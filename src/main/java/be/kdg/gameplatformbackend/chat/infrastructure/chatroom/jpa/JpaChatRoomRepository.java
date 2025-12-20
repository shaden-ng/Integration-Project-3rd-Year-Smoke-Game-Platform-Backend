package be.kdg.gameplatformbackend.chat.infrastructure.chatroom.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.chat.domain.ChatRoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaChatRoomRepository extends JpaRepository<JpaChatRoomEntity, UUID> {

    Optional<JpaChatRoomEntity> findByTypeAndLobbyId(ChatRoomType type, UUID lobbyId);
    Optional<JpaChatRoomEntity> findByConversationId(UUID conversationId);
    List<JpaChatRoomEntity> findByTypeAndParticipant(ChatRoomType type, PlayerId playerId);

}

