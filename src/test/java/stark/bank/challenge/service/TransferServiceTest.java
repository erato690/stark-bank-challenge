package stark.bank.challenge.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starkbank.Transfer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import stark.bank.challenge.entity.InvoiceEntity;
import stark.bank.challenge.entity.TransferEntity;
import stark.bank.challenge.entity.WebhookEventEntity;
import stark.bank.challenge.exception.StarkBankTransferException;
import stark.bank.challenge.mapper.TransferMapper;
import stark.bank.challenge.mapper.TransferMapperImpl;
import stark.bank.challenge.repository.TransferRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private StarkBankService starkBankService;

    @Mock
    private TransferRepository transferRepository;

    @Spy
    private TransferMapper transferMapper = new TransferMapperImpl();

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldCreateTransferSuccessfully() throws Exception {
        long amount = 100000L;
        
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setStarkInvoiceId("inv_123");
        invoice.setName("Test User");
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        
        Transfer mockTransfer = mock(Transfer.class);
        mockTransfer.id = "transfer_123";
        mockTransfer.amount = amount;
        mockTransfer.status = "created";
        
        when(starkBankService.createTransfer(anyLong(), anyString(), anyString(), anyString()))
                .thenReturn(mockTransfer);
        
        transferService.createTransfer(amount, invoice, webhookEvent);
        
        verify(starkBankService).createTransfer(
                eq(amount),
                anyString(),
                eq("inv_123"),
                eq("Test User")
        );
        verify(transferRepository).save(any(TransferEntity.class));
    }

    @Test
    void shouldPassCorrectAmountToStarkBank() throws Exception {
        long expectedAmount = 99500L;
        
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setStarkInvoiceId("inv_456");
        invoice.setName("Another User");
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        
        Transfer mockTransfer = mock(Transfer.class);
        mockTransfer.id = "transfer_456";
        mockTransfer.amount = expectedAmount;
        mockTransfer.status = "created";
        
        ArgumentCaptor<Long> amountCaptor = ArgumentCaptor.forClass(Long.class);
        
        when(starkBankService.createTransfer(anyLong(), anyString(), anyString(), anyString()))
                .thenReturn(mockTransfer);
        
        transferService.createTransfer(expectedAmount, invoice, webhookEvent);
        
        verify(starkBankService).createTransfer(
                amountCaptor.capture(),
                anyString(),
                anyString(),
                anyString()
        );
        
        assertEquals(expectedAmount, amountCaptor.getValue());
    }

    @Test
    void shouldThrowExceptionWhenStarkBankFails() throws Exception {
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setStarkInvoiceId("inv_fail");
        invoice.setName("Fail User");
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        
        when(starkBankService.createTransfer(anyLong(), anyString(), anyString(), anyString()))
                .thenThrow(new StarkBankTransferException("API Error"));
        
        assertThrows(StarkBankTransferException.class,
                () -> transferService.createTransfer(50000L, invoice, webhookEvent));
        
        verify(transferRepository, never()).save(any());
    }

    @Test
    void shouldPersistTransferWithCorrectData() throws Exception {
        long amount = 75000L;
        
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(1L);
        invoice.setStarkInvoiceId("inv_persist");
        invoice.setName("Persist User");
        
        WebhookEventEntity webhookEvent = new WebhookEventEntity();
        webhookEvent.setId(2L);
        
        Transfer mockTransfer = mock(Transfer.class);
        mockTransfer.id = "transfer_persist";
        mockTransfer.amount = amount;
        mockTransfer.status = "created";
        
        when(starkBankService.createTransfer(anyLong(), anyString(), anyString(), anyString()))
                .thenReturn(mockTransfer);
        
        transferService.createTransfer(amount, invoice, webhookEvent);
        
        verify(transferRepository).save(argThat(entity ->
            entity.getStarkTransferId().equals("transfer_persist") &&
            entity.getAmount() == amount &&
            entity.getStatus().equals("created") &&
            entity.getInvoice().equals(invoice) &&
            entity.getWebhookEvent().equals(webhookEvent)
        ));
    }
}
