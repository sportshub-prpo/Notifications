package si.sporthub.notifications.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class JpaSubscriptionRepository implements SubscriptionRepository {

    private final SubscriptionPanacheRepository panache;

    @Inject
    public JpaSubscriptionRepository(SubscriptionPanacheRepository panache) {
        this.panache = panache;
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
        panache.persist(entity);
        return toRecord(entity);
    }

    @Override
    public Optional<SubscriptionRecord> findById(UUID id) {
        return panache.findByIdOptional(id).map(this::toRecord);
    }

    @Override
    public Optional<SubscriptionRecord> findByUserAndTarget(UUID userId, SubscriptionTargetType targetType, String targetId) {
        return panache.find("userId = ?1 and targetType = ?2 and targetId = ?3", userId, targetType, targetId)
                .firstResultOptional()
                .map(this::toRecord);
    }

    @Override
    public List<SubscriptionRecord> findByUser(UUID userId, SubscriptionTargetType targetTypeFilter) {
        Sort sort = Sort.by("createdAt").and("id");
        List<SubscriptionEntity> entities = targetTypeFilter == null
                ? panache.list("userId", sort, userId)
                : panache.list("userId = ?1 and targetType = ?2", sort, userId, targetTypeFilter);
        return entities.stream().map(this::toRecord).toList();
    }

    @Override
    public boolean deleteById(UUID id) {
        return panache.deleteById(id);
    }

    private SubscriptionRecord toRecord(SubscriptionEntity e) {
        return new SubscriptionRecord(
                e.getId(), e.getUserId(), e.getTargetType(), e.getTargetId(), e.getCreatedAt()
        );
    }

    @ApplicationScoped
    public static class SubscriptionPanacheRepository implements PanacheRepositoryBase<SubscriptionEntity, UUID> {
    }
}