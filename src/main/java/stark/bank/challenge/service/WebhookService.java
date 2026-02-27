package stark.bank.challenge.service;

import com.starkbank.Event;
import com.starkbank.Invoice;
import com.starkbank.Project;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stark.bank.challenge.entity.InvoiceStatus;
import stark.bank.challenge.entity.WebhookEventEntity;
import stark.bank.challenge.exception.StarkBankTransferException;
import stark.bank.challenge.exception.WebhookValidationException;
import stark.bank.challenge.mapper.WebhookEventMapper;
import stark.bank.challenge.repository.WebhookEventRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private final Project project;
    private final WebhookEventRepository webhookEventRepository;
    private final WebhookEventMapper webhookEventMapper;
    private final InvoiceService invoiceService;

    @Transactional
    public void processInvoiceEvent(String payload, String signature) throws WebhookValidationException, StarkBankTransferException {
        Event event = validateAndParseEvent(payload, signature);

        log.atDebug().setMessage("Received event from webhook service")
                .addKeyValue("eventId", event.id)
                .addKeyValue("subscription", event.subscription)
                .log();

        if (webhookEventRepository.existsByEventId(event.id)) {
            log.atWarn().setMessage("Event already processed")
                    .addKeyValue("eventId", event.id)
                    .log();
            return;
        }
        
        WebhookEventEntity webhookEvent = webhookEventMapper.toEntity(event, payload);
        webhookEventRepository.save(webhookEvent);

        if (!"invoice".equals(event.subscription)) {
            log.atWarn().setMessage("Event subscription is not invoice")
                    .addKeyValue("subscription", event.subscription)
                    .log();
            return;
        }

        try {
            /**
             * Tive que fazer o parse direto por json porque pela a SDK esta com problema de cast
             */
            com.google.gson.Gson gson = new com.google.gson.Gson();
            com.google.gson.JsonObject jsonObject = gson.fromJson(payload, com.google.gson.JsonObject.class);
            com.google.gson.JsonObject eventJson = jsonObject.getAsJsonObject("event");
            com.google.gson.JsonObject logJson = eventJson.getAsJsonObject("log");
            
            Invoice.Log invoiceLog = gson.fromJson(logJson, Invoice.Log.class);
            
            if (invoiceLog == null) {
                log.atWarn().setMessage("Invoice log is null")
                        .addKeyValue("eventId", event.id)
                        .log();
                webhookEvent.setProcessed(false);
                webhookEvent.setErrorMessage("Invoice log is null");
                webhookEventRepository.save(webhookEvent);
                return;
            }

            
            InvoiceStatus status = InvoiceStatus.fromValue(invoiceLog.type);

            log.atDebug().setMessage("Processing event from webhook service")
                    .addKeyValue("event", event)
                    .log();

            switch (status) {
                case paid -> {
                    log.atInfo().setMessage("Invoice paid")
                            .addKeyValue("eventId", event.id)
                            .log();
                    invoiceService.handleInvoicePaid(invoiceLog.invoice);
                }
                case credited -> {
                    log.atInfo().setMessage("Invoice credited")
                            .addKeyValue("eventId", event.id)
                            .log();
                    invoiceService.handleInvoiceCredited(invoiceLog.invoice, webhookEvent);
                }
                default -> log.atInfo().setMessage("Invoice event not implemented")
                        .addKeyValue("type", invoiceLog.type)
                        .log();
            }
        
            webhookEvent.setProcessed(true);
            webhookEvent.setType(invoiceLog.type);
            webhookEventRepository.save(webhookEvent);
        } catch (Exception e) {
            log.atError().setMessage("Failed to process invoice event")
                    .setCause(e)
                    .log();
            
            webhookEvent.setProcessed(false);
            webhookEvent.setErrorMessage(e.getClass().getSimpleName() + ": " + e.getMessage());
            webhookEventRepository.save(webhookEvent);
            
            throw e;
        }
    }

    private Event validateAndParseEvent(String payload, String signature) throws WebhookValidationException {
        try {
            return Event.parse(payload, signature, project);
        } catch (Exception e) {
            log.atError().setMessage("Invalid webhook signature")
                    .setCause(e)
                    .log();
            throw new WebhookValidationException("Invalid webhook signature", e);
        }
    }
}
