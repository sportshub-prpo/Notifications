package si.sporthub.notifications.api;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import si.sporthub.notifications.api.generated.model.Subscription;
import si.sporthub.notifications.api.generated.model.SubscriptionTargetType;
import si.sporthub.notifications.persistence.SubscriptionRecord;

@Mapper(componentModel = "jakarta")
public interface SubscriptionMapper {

    @Mapping(target = "targetType", expression = "java(mapTargetType(record.targetType()))")
    Subscription toDto(SubscriptionRecord record);

    default SubscriptionTargetType mapTargetType(
            si.sporthub.notifications.persistence.SubscriptionTargetType targetType) {
        return targetType != null ? SubscriptionTargetType.valueOf(targetType.name()) : null;
    }
}