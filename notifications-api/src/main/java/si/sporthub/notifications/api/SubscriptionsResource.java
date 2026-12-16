package si.sporthub.notifications.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import si.sporthub.notifications.api.generated.SubscriptionsApi;
import si.sporthub.notifications.api.generated.model.CreateSubscriptionRequest;
import si.sporthub.notifications.api.generated.model.Subscription;
import si.sporthub.notifications.api.generated.model.SubscriptionPage;
import si.sporthub.notifications.api.generated.model.SubscriptionTargetType;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.ws.rs.Path;

@Path("/")
@ApplicationScoped
public class SubscriptionsResource implements SubscriptionsApi {

    @Override
    public Response createSubscription(CreateSubscriptionRequest request) {
        Subscription sub = mockSubscription(UUID.randomUUID(), request.getTargetType(), request.getTargetId());
        return Response.created(URI.create("/v1/subscriptions/" + sub.getId()))
               .entity(sub)
               .build();
    }

    @Override
    public Response deleteSubscription(UUID id) {
        return Response.noContent().build();
    }

    @Override
    public Response listSubscriptions(Integer limit, String after, SubscriptionTargetType targetType) {
        SubscriptionTargetType effectiveType = targetType != null ? targetType : SubscriptionTargetType.SPORT;
        Subscription sample = mockSubscription(UUID.randomUUID(), effectiveType, "basketball");
        SubscriptionPage page = new SubscriptionPage();
        page.setItems(List.of(sample));
        page.setNextCursor(null);
        return Response.ok(page).build();
    }

    private Subscription mockSubscription(UUID id, SubscriptionTargetType targetType, String targetId) {
        Subscription sub = new Subscription();
        sub.setId(id);
        sub.setUserId(UUID.randomUUID());
        sub.setTargetType(targetType);
        sub.setTargetId(targetId);
        sub.setCreatedAt(OffsetDateTime.now());
        return sub;
    }
}