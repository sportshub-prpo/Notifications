package si.sporthub.notifications.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.sporthub.notifications.persistence.SubscriptionRecord;
import si.sporthub.notifications.persistence.SubscriptionRepository;
import si.sporthub.notifications.persistence.SubscriptionTargetType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    SubscriptionRepository subscriptionRepository;

    @InjectMocks
    SubscriptionService service;

    @Test
    void createSubscription_savesNewSubscription() {
        UUID userId = UUID.randomUUID();
        when(subscriptionRepository.findByUserAndTarget(userId, SubscriptionTargetType.SPORT, "basketball"))
                .thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(SubscriptionRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        SubscriptionRecord created = service.createSubscription(userId, SubscriptionTargetType.SPORT, "basketball");

        assertEquals(userId, created.userId());
        assertEquals("basketball", created.targetId());
        verify(subscriptionRepository).save(any(SubscriptionRecord.class));
    }

    @Test
    void createSubscription_throwsConflictWhenDuplicate() {
        UUID userId = UUID.randomUUID();
        SubscriptionRecord existing = sampleSub(UUID.randomUUID(), userId, "basketball");
        when(subscriptionRepository.findByUserAndTarget(userId, SubscriptionTargetType.SPORT, "basketball"))
                .thenReturn(Optional.of(existing));

        assertThrows(SubscriptionConflictException.class, () ->
                service.createSubscription(userId, SubscriptionTargetType.SPORT, "basketball"));
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void deleteSubscription_throwsNotFoundWhenMissing() {
        UUID unknown = UUID.randomUUID();
        when(subscriptionRepository.deleteById(unknown)).thenReturn(false);

        assertThrows(SubscriptionNotFoundException.class, () -> service.deleteSubscription(unknown));
    }

    @Test
    void listSubscriptions_supportsCursorPagination() {
        UUID userId = UUID.randomUUID();
        SubscriptionRecord s1 = sampleSub(UUID.randomUUID(), userId, "basketball");
        SubscriptionRecord s2 = sampleSub(UUID.randomUUID(), userId, "tennis");
        SubscriptionRecord s3 = sampleSub(UUID.randomUUID(), userId, "football");

        when(subscriptionRepository.findByUser(userId, null)).thenReturn(List.of(s1, s2, s3));

        SubscriptionPageResult page1 = service.listSubscriptions(userId, 2, null, null);
        assertEquals(2, page1.items().size());
        assertEquals(s2.id().toString(), page1.nextCursor());

        SubscriptionPageResult page2 = service.listSubscriptions(userId, 2, page1.nextCursor(), null);
        assertEquals(1, page2.items().size());
        assertNull(page2.nextCursor());
    }

    private SubscriptionRecord sampleSub(UUID id, UUID userId, String targetId) {
        return new SubscriptionRecord(id, userId, SubscriptionTargetType.SPORT, targetId, OffsetDateTime.now());
    }
}
