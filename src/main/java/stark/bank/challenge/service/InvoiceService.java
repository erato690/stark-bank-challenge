package stark.bank.challenge.service;

import com.starkbank.Event;
import com.starkbank.Invoice;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stark.bank.challenge.entity.InvoiceStatus;
import stark.bank.challenge.entity.WebhookEventEntity;
import stark.bank.challenge.exception.InvoiceCreateException;
import stark.bank.challenge.exception.InvoiceNotFoundException;
import stark.bank.challenge.exception.StarkBankApiException;
import stark.bank.challenge.exception.StarkBankTransferException;
import stark.bank.challenge.mapper.InvoiceMapper;
import stark.bank.challenge.repository.InvoiceRepository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor()
public class InvoiceService {

    private final StarkBankService starkBankService;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceMapper invoiceMapper;
    private final GenerateDataService generateDataService;
    private final TransferService transferService;
    private final Random random = new Random();


    @Transactional
    public void createRandomInvoices() throws InvoiceCreateException {
        int count = random.nextInt(5) + 8;
        
        log.atInfo().setMessage("Starting invoice creation process").log();

        try {
            List<Invoice> invoices = generateInvoices(count);
            
            log.atInfo().setMessage("Sending invoices to Stark Bank API")
                    .addKeyValue("count", invoices.size())
                    .log();
                    
            List<Invoice> createdInvoices = starkBankService.createInvoices(invoices);

            log.atInfo().setMessage("Persisting invoices to database")
                    .addKeyValue("count", createdInvoices.size())
                    .log();
                    
            int savedCount = 0;
            
            for (Invoice invoice : createdInvoices) {
                try {

                    log.atDebug().setMessage("Show invoice")
                            .addKeyValue("invoice", invoice)
                            .log();

                    var entity = invoiceMapper.toEntity(invoice);
                    invoiceRepository.save(entity);
                    savedCount++;
                    
                    log.atDebug().setMessage("Invoice saved")
                            .addKeyValue("invoiceId", invoice.id)
                            .addKeyValue("amount", invoice.amount)
                            .log();
                } catch (Exception e) {
                    log.atError().setMessage("Failed to save invoice")
                            .addKeyValue("invoiceId", invoice.id)
                            .setCause(e)
                            .log();
                }
            }

            log.atInfo().setMessage("Invoice creation completed")
                    .addKeyValue("created", createdInvoices.size())
                    .addKeyValue("saved", savedCount)
                    .log();
                    
        } catch (StarkBankApiException e) {
            log.atError().setMessage("Failed to create invoices on Stark Bank API")
                    .setCause(e)
                    .log();
            throw new InvoiceCreateException("Error creating invoices", e);
        }
    }

    @Transactional
    public void handleInvoicePaid(Invoice event) {
        log.atInfo().setMessage("Processing invoice paid")
                .addKeyValue("invoiceId", event.id)
                .addKeyValue("nominalAmount", event.nominalAmount)
                .addKeyValue("amount", event.amount)
                .addKeyValue("discount", event.discountAmount.longValue())
                .addKeyValue("fine",  event.fineAmount.longValue())
                .addKeyValue("interest", event.interestAmount.longValue())
                .log();

        var invoiceDatabase = invoiceRepository.findByStarkInvoiceId(event.id);

        invoiceDatabase.ifPresentOrElse(item -> {
            item.setStatus(InvoiceStatus.paid);
            item.setAmount(event.amount.longValue());
            item.setFineAmount(event.fineAmount.longValue());
            item.setInterestAmount(event.interestAmount.longValue());
            item.setDiscountAmount(event.discountAmount.longValue());
            item.setPaymentDue(OffsetDateTime.now());

            invoiceRepository.save(item);
            
            log.atInfo().setMessage("Invoice updated to PAID")
                    .addKeyValue("invoiceId", event.id)
                    .log();
        }, () -> {
           invoiceNotFound(event.id);
        });
    }

    @Transactional
    public void handleInvoiceCredited(Invoice event, WebhookEventEntity webhookEventEntity) throws StarkBankTransferException {
        long transferAmount = event.amount.longValue() - event.fee;
        
        log.atInfo().setMessage("Processing invoice credited")
                .addKeyValue("nominalAmount", event.nominalAmount)
                .addKeyValue("amount", event.amount)
                .addKeyValue("discount", event.discountAmount.longValue())
                .addKeyValue("fine",  event.fineAmount.longValue())
                .addKeyValue("interest", event.interestAmount.longValue())
                .addKeyValue("transferAmount", transferAmount)
                .log();
        
        try {
            var invoiceDatabase = invoiceRepository.findByStarkInvoiceId(event.id);

            invoiceDatabase.ifPresentOrElse(item -> {
                item.setStatus(InvoiceStatus.credited);
                item.setAmount(event.amount.longValue());
                item.setFee(event.fee);
                invoiceRepository.save(item);

                try {
                    transferService.createTransfer(transferAmount, item,webhookEventEntity);
                } catch (StarkBankTransferException e) {
                    throw new RuntimeException(e);
                }

                log.atInfo().setMessage("Transfer created successfully")
                        .addKeyValue("invoiceId", event.id)
                        .log();
            }, () -> {
                invoiceNotFound(event.id);
            });

        } catch (Exception e) {
            log.atError().setMessage("Failed to create transfer")
                    .addKeyValue("invoiceId", event.id)
                    .setCause(e)
                    .log();
            throw new StarkBankTransferException("Failed to create transfer", e);
        }
    }



    private List<Invoice> generateInvoices(int count) throws InvoiceCreateException {
        List<Invoice> invoices = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            try {
                invoices.add(generateDataService.invoiceRandom());
            } catch (Exception e) {
                log.atError().setMessage("Failed to generate invoice")
                        .addKeyValue("index", 1)
                        .addKeyValue("total", count)
                        .setCause(e)
                        .log();
                throw new InvoiceCreateException("Error generating random invoice data", e);
            }
        }

        return invoices;
    }

    private void invoiceNotFound(String eventId){
        log.atWarn().setMessage("Invoice not found in database")
                .addKeyValue("invoiceId", eventId)
                .log();
        throw new InvoiceNotFoundException("Invoice not found in database");
    }




}
