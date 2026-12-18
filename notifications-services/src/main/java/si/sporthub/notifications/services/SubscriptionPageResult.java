package si.sporthub.notifications.services;

import si.sporthub.notifications.persistence.SubscriptionRecord;

import java.util.List;

public record SubscriptionPageResult(List<SubscriptionRecord> items, String nextCursor) {
}