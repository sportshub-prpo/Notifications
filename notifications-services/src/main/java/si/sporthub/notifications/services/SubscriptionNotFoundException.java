package si.sporthub.notifications.services;

import java.util.UUID;

public class SubscriptionNotFoundException extends RuntimeException {
    public SubscriptionNotFoundException(UUID id) {
        super("Subscription" + id + " not found ");
    }
}