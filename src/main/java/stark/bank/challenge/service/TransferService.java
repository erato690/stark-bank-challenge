package stark.bank.challenge.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starkbank.Transfer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stark.bank.challenge.entity.InvoiceEntity;
import stark.bank.challenge.entity.TransferEntity;
import stark.bank.challenge.entity.WebhookEventEntity;
import stark.bank.challenge.exception.StarkBankTransferException;
import stark.bank.challenge.mapper.TransferMapper;
import stark.bank.challenge.repository.TransferRepository;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService {

    private final StarkBankService starkBankService;
    private final TransferRepository transferRepository;
    private final TransferMapper transferMapper;
    private final ObjectMapper objectMapper;

    public void createTransfer(long amount, InvoiceEntity invoice, WebhookEventEntity webhookEventEntity)
            throws StarkBankTransferException {

        var externalId = UUID.randomUUID().toString();

        log.atInfo().setMessage("Creating transfer")
                .addKeyValue("amount", amount)
                .addKeyValue("invoiceId", invoice.getStarkInvoiceId())
                .addKeyValue("externalId", externalId)
                .log();

        Transfer transfer = starkBankService.createTransfer(amount, externalId, invoice.getStarkInvoiceId(), invoice.getName());

        try {
            String response = objectMapper.writeValueAsString(transfer);
            TransferEntity transferEntity = transferMapper.toEntity(transfer, invoice, webhookEventEntity, externalId, response);
            transferRepository.save(transferEntity);
            
            log.atInfo().setMessage("Transfer saved")
                    .addKeyValue("transferId", transfer.id)
                    .log();
        } catch (Exception e) {
            log.atError().setMessage("Failed to serialize transfer response")
                    .setCause(e)
                    .log();
            throw new StarkBankTransferException("Failed to save transfer", e);
        }
    }
}
