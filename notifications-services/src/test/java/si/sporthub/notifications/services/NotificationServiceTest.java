package si.sporthub.notifications.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.sporthub.notifications.persistence.NotificationChannel;
import si.sporthub.notifications.persistence.NotificationRecord;
import si.sporthub.notifications.persistence.NotificationRepository;
import si.sporthub.notifications.persistence.NotificationStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    NotificationRepository notificationRepository;

    @InjectMocks
    NotificationService service;

    @Test
    void markAsRead_setsReadAtTimestampAndSaves() {
        NotificationRecord unread = sampleNotification(UUID.randomUUID(), UUID.randomUUID(), null);
        when(notificationRepository.findById(unread.id())).thenReturn(Optional.of(unread));
        when(notificationRepository.save(any(NotificationRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationRecord updated = service.markAsRead(unread.id());

        assertNotNull(updated.readAt());
        verify(notificationRepository).save(any(NotificationRecord.class));
    }

    @Test
    void markAsRead_isIdempotentWhenAlreadyRead() {
        OffsetDateTime original = OffsetDateTime.now().minusHours(1);
        NotificationRecord alreadyRead = sampleNotification(UUID.randomUUID(), UUID.randomUUID(), original);
        when(notificationRepository.findById(alreadyRead.id())).thenReturn(Optional.of(alreadyRead));

        NotificationRecord result = service.markAsRead(alreadyRead.id());

        assertEquals(original, result.readAt());
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void markAsRead_throwsNotFoundForUnknownId() {
        UUID unknown = UUID.randomUUID();
        when(notificationRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class, () -> service.markAsRead(unknown));
    }

    @Test
    void listNotifications_supportsCursorPagination() {
        UUID userId = UUID.randomUUID();
        NotificationRecord n1 = sampleNotification(UUID.randomUUID(), userId, null);
        NotificationRecord n2 = sampleNotification(UUID.randomUUID(), userId, null);
        NotificationRecord n3 = sampleNotification(UUID.randomUUID(), userId, null);

        when(notificationRepository.findByUser(userId, true)).thenReturn(List.of(n1, n2, n3));

        NotificationPageResult page1 = service.listNotifications(userId, 2, null, true);
        assertEquals(2, page1.items().size());
        assertEquals(n2.id().toString(), page1.nextCursor());

        NotificationPageResult page2 = service.listNotifications(userId, 2, page1.nextCursor(), true);
        assertEquals(1, page2.items().size());
        assertNull(page2.nextCursor());
    }

    private NotificationRecord sampleNotification(UUID id, UUID userId, OffsetDateTime readAt) {
        return new NotificationRecord(id, userId, "SLOT_FREED", "Title", "Message",
                UUID.randomUUID(), NotificationChannel.IN_APP, NotificationStatus.SENT,
                0, readAt, OffsetDateTime.now().minusMinutes(5));
    }
}
