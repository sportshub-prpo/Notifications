package si.sporthub.notifications.services;

import si.sporthub.notifications.persistence.NotificationRecord;

import java.util.List;

public record NotificationPageResult(List<NotificationRecord> items, String nextCursor) {
}