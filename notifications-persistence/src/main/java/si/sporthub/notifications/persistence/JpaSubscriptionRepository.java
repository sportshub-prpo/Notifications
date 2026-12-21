package si.sporthub.notifications.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class JpaSubscriptionRepository implements SubscriptionRepository {

    private final EntityManager em;

    @Inject
    public JpaSubscriptionRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public SubscriptionRecord save(SubscriptionRecord subscription) {
        SubscriptionEntity entity = new SubscriptionEntity(
                subscription.id(),
                subscription.userId(),
                subscription.targetType(),
                subscription.targetId(),
                subscription.createdAt()
        );
        em.persist(entity);
        return toRecord(entity);
    }

    @Override
    public Optional<SubscriptionRecord> findById(UUID id) {
        return Optional.ofNullable(em.find(SubscriptionEntity.class, id))
                .map(this::toRecord);
    }

    @Override
    public Optional<SubscriptionRecord> findByUserAndTarget(UUID userId, SubscriptionTargetType targetType, String targetId) {
        List<SubscriptionEntity> results = em.createQuery(
                        "SELECT s FROM SubscriptionEntity s WHERE s.userId = :userId AND s.targetType = :targetType AND s.targetId = :targetId",
                        SubscriptionEntity.class)
                .setParameter("userId", userId)
                .setParameter("targetType", targetType)
                .setParameter("targetId", targetId)
                .getResultList();
        return results.stream().findFirst().map(this::toRecord);
    }

    @Override
    public List<SubscriptionRecord> findByUser(UUID userId, SubscriptionTargetType targetTypeFilter) {
        String jpql = targetTypeFilter == null
                ? "SELECT s FROM SubscriptionEntity s WHERE s.userId = :userId ORDER BY s.createdAt, s.id"
                : "SELECT s FROM SubscriptionEntity s WHERE s.userId = :userId AND s.targetType = :targetType ORDER BY s.createdAt, s.id";

        TypedQuery<SubscriptionEntity> query = em.createQuery(jpql, SubscriptionEntity.class)
                .setParameter("userId", userId);
        if (targetTypeFilter != null) {
            query.setParameter("targetType", targetTypeFilter);
        }
        return query.getResultList().stream().map(this::toRecord).toList();
    }

    @Override
    public boolean deleteById(UUID id) {
        SubscriptionEntity existing = em.find(SubscriptionEntity.class, id);
        if (existing == null) {
            return false;
        }
        em.remove(existing);
        return true;
    }

    private SubscriptionRecord toRecord(SubscriptionEntity e) {
        return new SubscriptionRecord(
                e.getId(), e.getUserId(), e.getTargetType(), e.getTargetId(), e.getCreatedAt()
        );
    }
}