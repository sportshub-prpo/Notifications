package si.sporthub.notifications.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import si.sporthub.notifications.api.generated.NotificationsApi;
import si.sporthub.notifications.api.generated.model.Notification;
import si.sporthub.notifications.api.generated.model.NotificationChannel;
import si.sporthub.notifications.api.generated.model.NotificationPage;
import si.sporthub.notifications.api.generated.model.NotificationStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.ws.rs.Path;


@Path("/")
@ApplicationScoped
public class NotificationsResource implements NotificationsApi {

    @Override
    public Response listNotifications(Integer limit, String after, Boolean unreadOnly) {
        Notification sample = mockNotification(UUID.randomUUID(), Boolean.TRUE.equals(unreadOnly) ? null : OffsetDateTime.now());
        NotificationPage page = new NotificationPage();
        page.setItems(List.of(sample));
        page.setNextCursor(null);
        return Response.ok(page).build();
    }

    @Override
    public Response markNotificationRead(UUID id) {
        Notification updated = mockNotification(id, OffsetDateTime.now());
        return Response.ok(updated).build();
    }

    private Notification mockNotification(UUID id, OffsetDateTime readAt) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setUserId(UUID.randomUUID());
        notification.setType("SLOT_FREED");
        notification.setTitle("A watched slot is now available");
        notification.setMessage("Court 1 is free today at 18:00.");
        notification.setReferenceId(UUID.randomUUID());
        notification.setChannel(NotificationChannel.IN_APP);
        notification.setStatus(NotificationStatus.SENT);
        notification.setRetryCount(0);
        notification.setReadAt(readAt);
        notification.setCreatedAt(OffsetDateTime.now().minusMinutes(5));
        return notification;
    }
}