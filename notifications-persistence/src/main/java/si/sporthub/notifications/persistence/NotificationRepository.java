package si.sporthub.notifications.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    NotificationRecord save(NotificationRecord notification);
    Optional<NotificationRecord> findById(UUID id);
    List<NotificationRecord> findByUser(UUID userId, boolean unreadOnly);
}