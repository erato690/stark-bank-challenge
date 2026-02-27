package stark.bank.challenge.service;

import com.starkbank.Invoice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import stark.bank.challenge.entity.InvoiceEntity;
import stark.bank.challenge.entity.InvoiceStatus;
import stark.bank.challenge.entity.WebhookEventEntity;
import stark.bank.challenge.exception.InvoiceCreateException;
import stark.bank.challenge.exception.InvoiceNotFoundException;
import stark.bank.challenge.exception.StarkBankApiException;
import stark.bank.challenge.mapper.InvoiceMapper;
import stark.bank.challenge.mapper.InvoiceMapperImpl;
import stark.bank.challenge.repository.InvoiceRepository;
import stark.bank.challenge.util.TestDataLoader;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private StarkBankService starkBankService;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Spy
    private InvoiceMapper invoiceMapper = new InvoiceMapperImpl();

    @Mock
    private GenerateDataService generateDataService;

    @Mock
    private TransferService transferService;

    @InjectMocks
    private InvoiceService invoiceService;

    @Test
    void shouldCreateRandomInvoicesSuccessfully() throws Exception {
        Invoice mockInvoice = mock(Invoice.class);
        mockInvoice.id = "123";
        mockInvoice.amount = 10000L;
        mockInvoice.nominalAmount = 10000L;
        mockInvoice.name = "Test";
        mockInvoice.taxId = "123.456.789-00";
        mockInvoice.tags = new String[]{"test"};
        
        InvoiceEntity mockEntity = new InvoiceEntity();
        mockEntity.setStarkInvoiceId("123");

        when(generateDataService.invoiceRandom()).thenReturn(mockInvoice);
        when(starkBankService.createInvoices(anyList())).thenReturn(List.of(mockInvoice));
        when(invoiceRepository.save(any(InvoiceEntity.class))).thenReturn(mockEntity);

        assertDoesNotThrow(() -> invoiceService.createRandomInvoices());

        verify(starkBankService, times(1)).createInvoices(anyList());
        verify(invoiceRepository, atLeastOnce()).save(any(InvoiceEntity.class));
    }

    @Test
    void shouldThrowInvoiceCreateExceptionWhenStarkBankApiFails() throws Exception {
        Invoice mockInvoice = mock(Invoice.class);

        when(generateDataService.invoiceRandom()).thenReturn(mockInvoice);
        when(starkBankService.createInvoices(anyList()))
                .thenThrow(new StarkBankApiException("API Error"));

        assertThrows(InvoiceCreateException.class, 
                () -> invoiceService.createRandomInvoices());

        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void shouldThrowInvoiceCreateExceptionWhenGenerateDataFails() throws Exception {
        when(generateDataService.invoiceRandom())
                .thenThrow(new RuntimeException("Generation Error"));

        assertThrows(InvoiceCreateException.class, 
                () -> invoiceService.createRandomInvoices());

        verify(starkBankService, never()).createInvoices(anyList());
    }

    @Test
    void shouldCalculateTransferAmountCorrectlyWhenInvoiceCredited() throws Exception {
        Invoice invoice = TestDataLoader.loadInvoice("invoice-credited-no-fee.json");
        
        InvoiceEntity invoiceEntity = new InvoiceEntity();
        invoiceEntity.setStarkInvoiceId(invoice.id);
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        
        when(invoiceRepository.findByStarkInvoiceId(invoice.id))
                .thenReturn(Optional.of(invoiceEntity));
        
        invoiceService.handleInvoiceCredited(invoice, webhookEvent);
        
        // REGRA: transferAmount = amount - fee (74039939 - 0 = 74039939)
        verify(transferService).createTransfer(
                eq(74039939L),
                eq(invoiceEntity),
                eq(webhookEvent)
        );
    }

    @Test
    void shouldCalculateTransferAmountWithFee() throws Exception {
        Invoice invoice = TestDataLoader.loadInvoice("invoice-credited-with-fee.json");
        
        InvoiceEntity invoiceEntity = new InvoiceEntity();
        invoiceEntity.setStarkInvoiceId(invoice.id);
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        
        when(invoiceRepository.findByStarkInvoiceId(invoice.id))
                .thenReturn(Optional.of(invoiceEntity));
        
        invoiceService.handleInvoiceCredited(invoice, webhookEvent);
        
        // REGRA: transferAmount = amount - fee (100000 - 500 = 99500)
        verify(transferService).createTransfer(
                eq(99500L),
                eq(invoiceEntity),
                eq(webhookEvent)
        );
    }

    @Test
    void shouldSavePaidInvoiceWithoutDiscount() throws Exception {
        Invoice invoice = TestDataLoader.loadInvoice("invoice-paid-no-discount.json");
        
        InvoiceEntity invoiceEntity = new InvoiceEntity();
        invoiceEntity.setStarkInvoiceId(invoice.id);
        invoiceEntity.setNominalAmount(invoice.nominalAmount.longValue());
        
        when(invoiceRepository.findByStarkInvoiceId(invoice.id))
                .thenReturn(Optional.of(invoiceEntity));
        
        invoiceService.handleInvoicePaid(invoice);
        
        // Assert - nominalAmount NÃO muda, amount é o valor pago
        verify(invoiceRepository).save(argThat(inv -> 
            inv.getStatus() == InvoiceStatus.paid &&
            inv.getAmount() == 74039939L &&
            inv.getNominalAmount() == 74039939L &&
            inv.getFineAmount() == 0L &&
            inv.getInterestAmount() == 0L &&
            inv.getDiscountAmount() == 0L
        ));
    }

    @Test
    void shouldSavePaidInvoiceWithDiscount() throws Exception {
        Invoice invoice = TestDataLoader.loadInvoice("invoice-paid-with-discount.json");
        
        InvoiceEntity invoiceEntity = new InvoiceEntity();
        invoiceEntity.setStarkInvoiceId(invoice.id);
        invoiceEntity.setNominalAmount(invoice.nominalAmount.longValue());
        
        when(invoiceRepository.findByStarkInvoiceId(invoice.id))
                .thenReturn(Optional.of(invoiceEntity));
        
        invoiceService.handleInvoicePaid(invoice);
        
        // Assert - nominalAmount NÃO muda, amount = nominalAmount - discountAmount
        verify(invoiceRepository).save(argThat(inv -> 
            inv.getStatus() == InvoiceStatus.paid &&
            inv.getAmount() == 56611586L &&
            inv.getNominalAmount() == 59591143L &&
            inv.getDiscountAmount() == 2979557L
        ));
    }

    @Test
    void shouldSaveCreditedInvoiceWithCorrectFee() throws Exception {
        Invoice invoice = TestDataLoader.loadInvoice("invoice-credited-with-fee.json");
        
        InvoiceEntity invoiceEntity = new InvoiceEntity();
        invoiceEntity.setStarkInvoiceId(invoice.id);
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        
        when(invoiceRepository.findByStarkInvoiceId(invoice.id))
                .thenReturn(Optional.of(invoiceEntity));
        
        invoiceService.handleInvoiceCredited(invoice, webhookEvent);
        
        // Assert - salva amount e fee
        verify(invoiceRepository).save(argThat(inv -> 
            inv.getStatus() == InvoiceStatus.credited &&
            inv.getAmount() == 100000L &&
            inv.getFee() == 500
        ));
    }

    @Test
    void shouldThrowExceptionWhenInvoiceNotFoundOnPaid() throws Exception {
        Invoice invoice = TestDataLoader.loadInvoice("invoice-paid-no-discount.json");
        invoice.id = "not_found";
        
        when(invoiceRepository.findByStarkInvoiceId("not_found"))
                .thenReturn(Optional.empty());
        
        assertThrows(InvoiceNotFoundException.class,
                () -> invoiceService.handleInvoicePaid(invoice));
    }

    @Test
    void shouldThrowExceptionWhenInvoiceNotFoundOnCredited() throws Exception {
        Invoice invoice = TestDataLoader.loadInvoice("invoice-credited-no-fee.json");
        invoice.id = "not_found";
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        
        when(invoiceRepository.findByStarkInvoiceId("not_found"))
                .thenReturn(Optional.empty());
        
        assertThrows(stark.bank.challenge.exception.StarkBankTransferException.class,
                () -> invoiceService.handleInvoiceCredited(invoice, webhookEvent));
    }
}
