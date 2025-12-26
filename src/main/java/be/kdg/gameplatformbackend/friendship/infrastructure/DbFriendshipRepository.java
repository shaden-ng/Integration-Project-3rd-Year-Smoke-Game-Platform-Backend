package be.kdg.gameplatformbackend.friendship.infrastructure;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.friendship.domain.Friendship;
import be.kdg.gameplatformbackend.friendship.domain.FriendshipRepository;
import be.kdg.gameplatformbackend.friendship.infrastructure.jpa.JpaFriendshipEntity;
import be.kdg.gameplatformbackend.friendship.infrastructure.jpa.JpaFriendshipRepository;
import be.kdg.gameplatformbackend.games.infrastructure.jpa.JpaGameRepository;
import org.jmolecules.ddd.annotation.Repository;

@Repository
public class DbFriendshipRepository implements FriendshipRepository {
    private final JpaFriendshipRepository jpaFriendshipRepository;

    public DbFriendshipRepository(JpaFriendshipRepository jpaFriendshipRepository) {
        this.jpaFriendshipRepository = jpaFriendshipRepository;
    }

    @Override
    public boolean existsBetween(PlayerId senderId, PlayerId receiverId) {
        return jpaFriendshipRepository
                .existsBySenderIdAndReceiverIdOrSenderIdAndReceiverId(
                        senderId,
                        receiverId,
                        receiverId,
                        senderId
                );
    }

    @Override
    public void addFriendship(Friendship friendship) {
        JpaFriendshipEntity jpaFriendshipEntity = JpaFriendshipEntity.fromDomain(friendship);
        jpaFriendshipRepository.save(jpaFriendshipEntity);
    }
}
