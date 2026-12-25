package si.sporthub.notifications.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class JpaNotificationRepository implements NotificationRepository {

    private final NotificationPanacheRepository panache;

    @Inject
    public JpaNotificationRepository(NotificationPanacheRepository panache) {
        this.panache = panache;
    }

    @Override
    public NotificationRecord save(NotificationRecord notification) {
        NotificationEntity existing = panache.findById(notification.id());
        if (existing == null) {
            NotificationEntity entity = new NotificationEntity(
                    notification.id(), notification.userId(), notification.type(),
                    notification.title(), notification.message(), notification.referenceId(),
                    notification.channel(), notification.status(), notification.retryCount(),
                    notification.readAt(), notification.createdAt()
            );
            panache.persist(entity);
            return toRecord(entity);
        }
        existing.setStatus(notification.status());
        existing.setRetryCount(notification.retryCount());
        existing.setReadAt(notification.readAt());
        return toRecord(existing);
    }

    @Override
    public Optional<NotificationRecord> findById(UUID id) {
        return panache.findByIdOptional(id).map(this::toRecord);
    }

    @Override
    public List<NotificationRecord> findByUser(UUID userId, boolean unreadOnly) {
        Sort sort = Sort.by("createdAt").and("id");
        List<NotificationEntity> entities = unreadOnly
                ? panache.list("userId = ?1 and readAt is null", sort, userId)
                : panache.list("userId", sort, userId);
        return entities.stream().map(this::toRecord).toList();
    }

    private NotificationRecord toRecord(NotificationEntity e) {
        return new NotificationRecord(
                e.getId(), e.getUserId(), e.getType(), e.getTitle(), e.getMessage(),
                e.getReferenceId(), e.getChannel(), e.getStatus(), e.getRetryCount(),
                e.getReadAt(), e.getCreatedAt()
        );
    }

    @ApplicationScoped
    public static class NotificationPanacheRepository implements PanacheRepositoryBase<NotificationEntity, UUID> {
    }
}