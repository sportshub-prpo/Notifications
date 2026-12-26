package si.sporthub.notifications.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.sporthub.notifications.persistence.NotificationChannel;
import si.sporthub.notifications.persistence.NotificationRecord;
import si.sporthub.notifications.persistence.NotificationRepository;
import si.sporthub.notifications.persistence.NotificationStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Inject
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public NotificationRecord createNotification(UUID userId, String type, String title,
                                                 String message, UUID referenceId,
                                                 NotificationChannel channel,
                                                 NotificationStatus status, int retryCount) {
        NotificationRecord created = new NotificationRecord(
                UUID.randomUUID(),
                userId,
                type,
                title,
                message,
                referenceId,
                channel,
                status,
                retryCount,
                null,
                OffsetDateTime.now()
        );
        return notificationRepository.save(created);
    }

    public NotificationPageResult listNotifications(UUID userId, int limit, String after, boolean unreadOnly) {
        List<NotificationRecord> all = notificationRepository.findByUser(userId, unreadOnly);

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
        List<NotificationRecord> page = all.subList(startIdx, endIdx);
        String nextCursor = endIdx < all.size() ? page.getLast().id().toString() : null;
        return new NotificationPageResult(page, nextCursor);
    }

    @Transactional
    public NotificationRecord markAsRead(UUID id) {
        NotificationRecord current = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));

        if (current.readAt() != null) {
            return current; // idempotent: keep original readAt timestamp
        }

        NotificationRecord updated = new NotificationRecord(
                current.id(),
                current.userId(),
                current.type(),
                current.title(),
                current.message(),
                current.referenceId(),
                current.channel(),
                current.status(),
                current.retryCount(),
                OffsetDateTime.now(),
                current.createdAt()
        );
        return notificationRepository.save(updated);
    }
}