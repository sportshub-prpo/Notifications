package si.sporthub.notifications.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.sporthub.notifications.persistence.SubscriptionRecord;
import si.sporthub.notifications.persistence.SubscriptionRepository;
import si.sporthub.notifications.persistence.SubscriptionTargetType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    @Inject
    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional
    public SubscriptionRecord createSubscription(UUID userId, SubscriptionTargetType targetType, String targetId) {
        if (subscriptionRepository.findByUserAndTarget(userId, targetType, targetId).isPresent()) {
            throw new SubscriptionConflictException(
                    "Already subscribed to " + targetType + " " + targetId);
        }

        SubscriptionRecord created = new SubscriptionRecord(
                UUID.randomUUID(),
                userId,
                targetType,
                targetId,
                OffsetDateTime.now()
        );
        return subscriptionRepository.save(created);
    }

    public SubscriptionPageResult listSubscriptions(UUID userId, int limit, String after,
                                                    SubscriptionTargetType targetType) {
        List<SubscriptionRecord> all = subscriptionRepository.findByUser(userId, targetType);

        int startIdx = 0;
        if (after != null && !after.isBlank()) {
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).id().toString().equals(after)) {
                    startIdx = i + 1;
                    break;
                }
            }
        }

        int endIdx = Math.min(startIdx + limit, all.size());
        List<SubscriptionRecord> page = all.subList(startIdx, endIdx);
        String nextCursor = endIdx < all.size() ? page.getLast().id().toString() : null;
        return new SubscriptionPageResult(page, nextCursor);
    }

    @Transactional
    public void deleteSubscription(UUID id) {
        if (!subscriptionRepository.deleteById(id)) {
            throw new SubscriptionNotFoundException(id);
        }
    }
}
