package stark.bank.challenge.mapper;

import com.starkbank.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import stark.bank.challenge.entity.WebhookEventEntity;

@Mapper(componentModel = "spring")
public interface WebhookEventMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "eventId", source = "event.id")
    @Mapping(target = "subscription", source = "event.subscription")
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "payload", source = "payload")
    @Mapping(target = "processed", constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    WebhookEventEntity toEntity(Event event, String payload);
}
