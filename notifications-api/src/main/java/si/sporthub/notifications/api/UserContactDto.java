package si.sporthub.notifications.api;

import java.util.UUID;

public record UserContactDto(
        UUID id,
        String email,
        boolean emailNotificationsEnabled,
        boolean inAppNotificationsEnabled
) {
}