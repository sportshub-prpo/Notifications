package si.sporthub.notifications.api;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import si.sporthub.notifications.api.generated.model.Notification;
import si.sporthub.notifications.api.generated.model.NotificationChannel;
import si.sporthub.notifications.api.generated.model.NotificationStatus;
import si.sporthub.notifications.persistence.NotificationRecord;

@Mapper(componentModel = "jakarta")
public interface NotificationMapper {

    @Mapping(target = "channel", expression = "java(mapChannel(record.channel()))")
    @Mapping(target = "status", expression = "java(mapStatus(record.status()))")
    Notification toDto(NotificationRecord record);

    default NotificationChannel mapChannel(si.sporthub.notifications.persistence.NotificationChannel channel) {
        return channel != null ? NotificationChannel.valueOf(channel.name()) : null;
    }

    default NotificationStatus mapStatus(si.sporthub.notifications.persistence.NotificationStatus status) {
        return status != null ? NotificationStatus.valueOf(status.name()) : null;
    }
}