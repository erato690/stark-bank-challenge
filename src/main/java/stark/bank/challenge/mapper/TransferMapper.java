package stark.bank.challenge.mapper;

import com.starkbank.Transfer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import stark.bank.challenge.entity.InvoiceEntity;
import stark.bank.challenge.entity.TransferEntity;
import stark.bank.challenge.entity.WebhookEventEntity;
import stark.bank.challenge.exception.StarkBankTransferException;

@Mapper(componentModel = "spring")
public interface TransferMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "starkTransferId", source = "transfer.id")
    @Mapping(target = "invoice", source = "invoice")
    @Mapping(target = "webhookEvent", source = "webhookEvent")
    @Mapping(target = "amount", source = "transfer.amount")
    @Mapping(target = "status", source = "transfer.status")
    @Mapping(target = "externalId", source = "externalId")
    @Mapping(target = "response", source = "response")
    @Mapping(target = "createdAt", ignore = true)
    TransferEntity toEntity(Transfer transfer, InvoiceEntity invoice, WebhookEventEntity webhookEvent, String externalId, String response);
}
