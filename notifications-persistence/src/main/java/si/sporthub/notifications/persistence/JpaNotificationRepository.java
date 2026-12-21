package si.sporthub.notifications.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class JpaNotificationRepository implements NotificationRepository {

    private final EntityManager em;

    @Inject
    public JpaNotificationRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public NotificationRecord save(NotificationRecord notification) {
        NotificationEntity existing = em.find(NotificationEntity.class, notification.id());
        if (existing == null) {
            NotificationEntity entity = new NotificationEntity(
                    notification.id(), notification.userId(), notification.type(),
                    notification.title(), notification.message(), notification.referenceId(),
                    notification.channel(), notification.status(), notification.retryCount(),
                    notification.readAt(), notification.createdAt()
            );
            em.persist(entity);
            return toRecord(entity);
        }
        existing.setStatus(notification.status());
        existing.setRetryCount(notification.retryCount());
        existing.setReadAt(notification.readAt());
        return toRecord(existing);
    }

    @Override
    public Optional<NotificationRecord> findById(UUID id) {
        return Optional.ofNullable(em.find(NotificationEntity.class, id))
                .map(this::toRecord);
    }

    @Override
    public List<NotificationRecord> findByUser(UUID userId, boolean unreadOnly) {
        String jpql = unreadOnly
                ? "SELECT n FROM NotificationEntity n WHERE n.userId = :userId AND n.readAt IS NULL ORDER BY n.createdAt, n.id"
                : "SELECT n FROM NotificationEntity n WHERE n.userId = :userId ORDER BY n.createdAt, n.id";

        return em.createQuery(jpql, NotificationEntity.class)
                .setParameter("userId", userId)
                .getResultList()
                .stream()
                .map(this::toRecord)
                .toList();
    }

    private NotificationRecord toRecord(NotificationEntity e) {
        return new NotificationRecord(
                e.getId(), e.getUserId(), e.getType(), e.getTitle(), e.getMessage(),
                e.getReferenceId(), e.getChannel(), e.getStatus(), e.getRetryCount(),
                e.getReadAt(), e.getCreatedAt()
        );
    }
}