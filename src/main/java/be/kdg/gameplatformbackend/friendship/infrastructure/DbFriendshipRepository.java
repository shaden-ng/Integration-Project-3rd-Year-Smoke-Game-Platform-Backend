package be.kdg.gameplatformbackend.friendship.infrastructure;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipId;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipRepository;
import be.kdg.gameplatformbackend.friendship.infrastructure.jpa.JpaFriendshipEntity;
import be.kdg.gameplatformbackend.friendship.infrastructure.jpa.JpaFriendshipRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbFriendshipRepository implements FriendshipRepository {
    private final JpaFriendshipRepository jpaFriendshipRepository;

    public DbFriendshipRepository(JpaFriendshipRepository jpaFriendshipRepository) {
        this.jpaFriendshipRepository = jpaFriendshipRepository;
    }

    @Override
    public boolean existsBetween(PlayerId senderId, PlayerId receiverId) {
        return jpaFriendshipRepository
                .existsFriendship(
                        senderId.id(),
                        receiverId.id()
                );
    }

    @Override
    public void addFriendship(Friendship friendship) {
        JpaFriendshipEntity jpaFriendshipEntity = JpaFriendshipEntity.fromDomain(friendship);
        jpaFriendshipRepository.save(jpaFriendshipEntity);
    }

    @Override
    public Optional<Friendship> getFriendship(PlayerId senderId, PlayerId receiverId) {
        return jpaFriendshipRepository.findFriendship(senderId.id(), receiverId.id()).map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public void save(Friendship friendship) {
        jpaFriendshipRepository.save(JpaFriendshipEntity.fromDomain(friendship));
    }

    @Override
    public List<Friendship> getAllAcceptedFriendship(PlayerId playerId) {
        return jpaFriendshipRepository.getAllAcceptedFriendship(playerId.id()).stream().map(JpaFriendshipEntity::toDomain).toList();
    }

    @Override
    public void deleteFriendship(FriendshipId friendshipId) {
        jpaFriendshipRepository.deleteById(friendshipId.id());
    }
}
