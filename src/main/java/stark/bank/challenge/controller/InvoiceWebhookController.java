package stark.bank.challenge.controller;

import com.starkbank.Event;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import stark.bank.challenge.exception.StarkBankTransferException;
import stark.bank.challenge.exception.WebhookValidationException;
import stark.bank.challenge.service.InvoiceService;
import stark.bank.challenge.service.WebhookService;

@Slf4j
@RestController
@RequestMapping("/api/v1/webhook")
@RequiredArgsConstructor
public class InvoiceWebhookController {

    private final WebhookService webhookService;

    private final InvoiceService invoiceService;

    @PostMapping("/invoices")
    @ResponseStatus(HttpStatus.OK)
    public void receiveInvoiceEvent(
            @RequestBody String payload,
            @RequestHeader("Digital-Signature") String signature
    ) throws WebhookValidationException, StarkBankTransferException {
        log.atInfo().setMessage("Invoice webhook event received").log();
        
        webhookService.processInvoiceEvent(payload,signature);
        
        log.atInfo().setMessage("Invoice webhook event processed").log();
    }
}
