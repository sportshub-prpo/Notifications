package si.sporthub.notifications.persistence;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationRecord(
        UUID id,
        UUID userId,
        String type,
        String title,
        String message,
        UUID referenceId,
        NotificationChannel channel,
        NotificationStatus status,
        int retryCount,
        OffsetDateTime readAt,
        OffsetDateTime createdAt
) {}