package si.sporthub.notifications.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository {
    SubscriptionRecord save(SubscriptionRecord subscription);
    Optional<SubscriptionRecord> findById(UUID id);
    Optional<SubscriptionRecord> findByUserAndTarget(UUID userId, SubscriptionTargetType targetType, String targetId);
    List<SubscriptionRecord> findByUser(UUID userId, SubscriptionTargetType targetTypeFilter);
    boolean deleteById(UUID id);
}