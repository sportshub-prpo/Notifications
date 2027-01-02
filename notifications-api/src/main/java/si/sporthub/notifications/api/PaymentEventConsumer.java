package si.sporthub.notifications.api;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;
import si.sporthub.notifications.persistence.NotificationChannel;
import si.sporthub.notifications.persistence.NotificationStatus;
import si.sporthub.notifications.services.NotificationService;

import java.util.Optional;

@ApplicationScoped
public class PaymentEventConsumer {

    private static final Logger LOG = Logger.getLogger(PaymentEventConsumer.class);

    private final NotificationService notificationService;
    private final UsersClient usersClient;
    private final Mailer mailer;

    @Inject
    public PaymentEventConsumer(NotificationService notificationService,
                                @RestClient UsersClient usersClient,
                                Mailer mailer) {
        this.notificationService = notificationService;
        this.usersClient = usersClient;
        this.mailer = mailer;
    }

    @Incoming("payments-events")
    public void onPaymentEvent(IncomingPaymentEvent event) {
        boolean succeeded = "PaymentSucceeded".equals(event.eventType());
        String type = succeeded ? "PAYMENT_SUCCEEDED" : "PAYMENT_FAILED";
        String title = succeeded ? "Payment confirmed" : "Payment failed";
        String message = succeeded
                ? "Your payment of " + event.amount() + " " + event.currency() + " succeeded."
                : "Your payment of " + event.amount() + " " + event.currency() + " failed: "
                + (event.reason() != null ? event.reason() : "unknown reason");

        Optional<UserContactDto> contact = fetchContact(event);

        // save inapp notification unless user explicitly disabled it
        boolean inAppEnabled = contact.map(UserContactDto::inAppNotificationsEnabled).orElse(true);
        if (inAppEnabled) {
            notificationService.createNotification(
                    event.userId(), type, title, message,
                    event.paymentId(), NotificationChannel.IN_APP, NotificationStatus.SENT, 0
            );
        }

        // Send email if we resolved the user's email and they have email alerts enabled
        if (contact.isPresent() && contact.get().emailNotificationsEnabled()) {
            sendEmail(event, contact.get().email(), type, title, message);
        }
    }

    private Optional<UserContactDto> fetchContact(IncomingPaymentEvent event) {
        try {
            return Optional.ofNullable(usersClient.getUserContact(event.userId()));
        } catch (Exception e) {
            LOG.warnf("Could not reach Users service for user %s: %s", event.userId(), e.getMessage());
            return Optional.empty();
        }
    }

    private void sendEmail(IncomingPaymentEvent event, String email, String type, String title, String message) {
        try {
            mailer.send(Mail.withText(email, title, message));
            LOG.infof("Dispatched email notification (mocked by default) to %s: %s", email, title);
            notificationService.createNotification(
                    event.userId(), type, title, message,
                    event.paymentId(), NotificationChannel.EMAIL, NotificationStatus.SENT, 0
            );
        } catch (Exception e) {
            LOG.warnf("Failed to send email to %s: %s", email, e.getMessage());
            notificationService.createNotification(
                    event.userId(), type, title, message,
                    event.paymentId(), NotificationChannel.EMAIL, NotificationStatus.FAILED, 1
            );
        }
    }
}