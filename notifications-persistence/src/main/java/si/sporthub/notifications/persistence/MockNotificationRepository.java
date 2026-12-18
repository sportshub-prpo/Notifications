package si.sporthub.notifications.persistence;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class MockNotificationRepository implements NotificationRepository {

    private static final UUID DEMO_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final Map<UUID, NotificationRecord> store = new ConcurrentHashMap<>();

    public MockNotificationRepository() {
        UUID sampleId = UUID.fromString("00000000-0000-0000-0000-000000000101");
        store.put(sampleId, new NotificationRecord(
                sampleId,
                DEMO_USER_ID,
                "SLOT_FREED",
                "A watched slot is now available",
                "Court 1 is free today at 18:00.",
                UUID.fromString("00000000-0000-0000-0000-000000000201"),
                NotificationChannel.IN_APP,
                NotificationStatus.SENT,
                0,
                null,
                OffsetDateTime.now().minusMinutes(5)
        ));
    }

    @Override
    public NotificationRecord save(NotificationRecord notification) {
        store.put(notification.id(), notification);
        return notification;
    }

    @Override
    public Optional<NotificationRecord> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<NotificationRecord> findByUser(UUID userId, boolean unreadOnly) {
        return store.values().stream()
                .filter(n -> n.userId().equals(userId))
                .filter(n -> !unreadOnly || n.readAt() == null)
                .sorted(Comparator.comparing(NotificationRecord::createdAt)
                        .thenComparing(NotificationRecord::id))
                .toList();
    }
}