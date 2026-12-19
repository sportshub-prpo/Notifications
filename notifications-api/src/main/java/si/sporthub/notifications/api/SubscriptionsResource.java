package si.sporthub.notifications.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import si.sporthub.notifications.api.generated.SubscriptionsApi;
import si.sporthub.notifications.api.generated.model.CreateSubscriptionRequest;
import si.sporthub.notifications.api.generated.model.Problem;
import si.sporthub.notifications.api.generated.model.Subscription;
import si.sporthub.notifications.api.generated.model.SubscriptionPage;
import si.sporthub.notifications.api.generated.model.SubscriptionTargetType;
import si.sporthub.notifications.persistence.SubscriptionRecord;
import si.sporthub.notifications.services.SubscriptionConflictException;
import si.sporthub.notifications.services.SubscriptionNotFoundException;
import si.sporthub.notifications.services.SubscriptionPageResult;
import si.sporthub.notifications.services.SubscriptionService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Path("/")
@ApplicationScoped
public class SubscriptionsResource implements SubscriptionsApi {

    private static final UUID DEMO_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final SubscriptionService subscriptionService;

    @Inject
    public SubscriptionsResource(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @Override
    public Response createSubscription(CreateSubscriptionRequest request) {
        try {
            var domainTargetType = si.sporthub.notifications.persistence.SubscriptionTargetType
                    .valueOf(request.getTargetType().name());
            SubscriptionRecord created = subscriptionService.createSubscription(
                    DEMO_USER_ID, // replaced with Keycloak JWT sub in t14
                    domainTargetType,
                    request.getTargetId()
            );
            Subscription dto = toDto(created);
            return Response.created(URI.create("/v1/subscriptions/" + dto.getId()))
                    .entity(dto)
                    .build();
        } catch (SubscriptionConflictException e) {
            return problem(Response.Status.CONFLICT, "Subscription already exists", e.getMessage(),
                    "/v1/subscriptions");
        }
    }

    @Override
    public Response listSubscriptions(Integer limit, String after, SubscriptionTargetType targetType) {
        var domainTargetType = targetType != null
                ? si.sporthub.notifications.persistence.SubscriptionTargetType.valueOf(targetType.name())
                : null;
        SubscriptionPageResult result = subscriptionService.listSubscriptions(
                DEMO_USER_ID, limit, after, domainTargetType);

        List<Subscription> items = result.items().stream().map(this::toDto).toList();
        SubscriptionPage page = new SubscriptionPage();
        page.setItems(items);
        page.setNextCursor(result.nextCursor());
        return Response.ok(page).build();
    }

    @Override
    public Response deleteSubscription(UUID id) {
        try {
            subscriptionService.deleteSubscription(id);
            return Response.noContent().build();
        } catch (SubscriptionNotFoundException e) {
            return problem(Response.Status.NOT_FOUND, "Subscription not found", e.getMessage(),
                    "/v1/subscriptions/" + id);
        }
    }

    private Subscription toDto(SubscriptionRecord r) {
        Subscription dto = new Subscription();
        dto.setId(r.id());
        dto.setUserId(r.userId());
        dto.setTargetType(SubscriptionTargetType.valueOf(r.targetType().name()));
        dto.setTargetId(r.targetId());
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