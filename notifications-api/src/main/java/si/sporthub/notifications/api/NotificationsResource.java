package si.sporthub.notifications.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import si.sporthub.notifications.api.generated.NotificationsApi;
import si.sporthub.notifications.api.generated.model.Notification;
import si.sporthub.notifications.api.generated.model.NotificationChannel;
import si.sporthub.notifications.api.generated.model.NotificationPage;
import si.sporthub.notifications.api.generated.model.NotificationStatus;
import si.sporthub.notifications.api.generated.model.Problem;
import si.sporthub.notifications.persistence.NotificationRecord;
import si.sporthub.notifications.services.NotificationNotFoundException;
import si.sporthub.notifications.services.NotificationPageResult;
import si.sporthub.notifications.services.NotificationService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Path("/")
@ApplicationScoped
public class NotificationsResource implements NotificationsApi {

    private static final UUID DEMO_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final NotificationService notificationService;

    @Inject
    public NotificationsResource(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public Response listNotifications(Integer limit, String after, Boolean unreadOnly) {
        NotificationPageResult result = notificationService.listNotifications(
                DEMO_USER_ID, // replaced with Keycloak JWT sub in t14
                limit,
                after,
                Boolean.TRUE.equals(unreadOnly)
        );
        List<Notification> items = result.items().stream().map(this::toDto).toList();
        NotificationPage page = new NotificationPage();
        page.setItems(items);
        page.setNextCursor(result.nextCursor());
        return Response.ok(page).build();
    }

    @Override
    public Response markNotificationRead(UUID id) {
        try {
            NotificationRecord updated = notificationService.markAsRead(id);
            return Response.ok(toDto(updated)).build();
        } catch (NotificationNotFoundException e) {
            return problem(Response.Status.NOT_FOUND, "Notification not found", e.getMessage(),
                    "/v1/notifications/" + id + "/read");
        }
    }

    private Notification toDto(NotificationRecord r) {
        Notification dto = new Notification();
        dto.setId(r.id());
        dto.setUserId(r.userId());
        dto.setType(r.type());
        dto.setTitle(r.title());
        dto.setMessage(r.message());
        dto.setReferenceId(r.referenceId());
        dto.setChannel(NotificationChannel.valueOf(r.channel().name()));
        dto.setStatus(NotificationStatus.valueOf(r.status().name()));
        dto.setRetryCount(r.retryCount());
        dto.setReadAt(r.readAt());
        dto.setCreatedAt(r.createdAt());
        return dto;
    }

    private Response problem(Response.Status status, String title, String detail, String instance) {
        Problem p = new Problem();
        p.setType(URI.create("https://sporthub.si/problems/" + status.name().toLowerCase().replace('_', '-')));
        p.setTitle(title);
        p.setStatus(status.getStatusCode());
        p.setDetail(detail);
        p.setInstance(instance);
        return Response.status(status)
                .type("application/problem+json")
                .entity(p)
                .build();
    }
}