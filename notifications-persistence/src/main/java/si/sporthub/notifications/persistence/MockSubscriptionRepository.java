package si.sporthub.notifications.persistence;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class MockSubscriptionRepository implements SubscriptionRepository {

    private final Map<UUID, SubscriptionRecord> store = new ConcurrentHashMap<>();

    @Override
    public SubscriptionRecord save(SubscriptionRecord subscription) {
        store.put(subscription.id(), subscription);
        return subscription;
    }

    @Override
    public Optional<SubscriptionRecord> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<SubscriptionRecord> findByUserAndTarget(UUID userId, SubscriptionTargetType targetType, String targetId) {
        return store.values().stream()
                .filter(s -> s.userId().equals(userId)
                        && s.targetType() == targetType
                        && s.targetId().equals(targetId))
                .findFirst();
    }

    @Override
    public List<SubscriptionRecord> findByUser(UUID userId, SubscriptionTargetType targetTypeFilter) {
        return store.values().stream()
                .filter(s -> s.userId().equals(userId))
                .filter(s -> targetTypeFilter == null || s.targetType() == targetTypeFilter)
                .sorted(Comparator.comparing(SubscriptionRecord::createdAt)
                        .thenComparing(SubscriptionRecord::id))
                .toList();
    }

    @Override
    public boolean deleteById(UUID id) {
        return store.remove(id) != null;
    }
}