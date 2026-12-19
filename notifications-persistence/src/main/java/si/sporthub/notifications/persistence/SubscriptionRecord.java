package si.sporthub.notifications.persistence;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SubscriptionRecord(
        UUID id,
        UUID userId,
        SubscriptionTargetType targetType,
        String targetId,
        OffsetDateTime createdAt
) {}