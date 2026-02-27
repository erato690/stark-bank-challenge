package stark.bank.challenge.service;

import com.starkbank.Event;
import com.starkbank.Invoice;
import com.starkbank.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import stark.bank.challenge.entity.WebhookEventEntity;
import stark.bank.challenge.mapper.WebhookEventMapper;
import stark.bank.challenge.mapper.WebhookEventMapperImpl;
import stark.bank.challenge.repository.WebhookEventRepository;
import stark.bank.challenge.util.TestDataLoader;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebhookServiceTest {

    @Mock
    private Project project;

    @Mock
    private WebhookEventRepository webhookEventRepository;

    @Spy
    private WebhookEventMapper webhookEventMapper = new WebhookEventMapperImpl();

    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private WebhookService webhookService;

    @Test
    void shouldSkipAlreadyProcessedEvent() throws Exception {
        String payload = TestDataLoader.loadWebhookPayload("webhook-event-paid.json");
        String signature = "valid_signature";
        
        Event mockEvent = mock(Event.class);
        mockEvent.id = "5926317121863680";
        mockEvent.subscription = "invoice";
        
        // Simula que o evento já foi processado
        when(webhookEventRepository.existsByEventId("5926317121863680")).thenReturn(true);
        
        // Mock do Event.parse (método estático)
        try (var mockedStatic = mockStatic(Event.class)) {
            mockedStatic.when(() -> Event.parse(payload, signature, project))
                    .thenReturn(mockEvent);
            
            webhookService.processInvoiceEvent(payload, signature);
            
            // Não deve processar novamente
            verify(invoiceService, never()).handleInvoicePaid(any());
            verify(invoiceService, never()).handleInvoiceCredited(any(), any());
            verify(webhookEventRepository, never()).save(any());
        }
    }

    @Test
    void shouldSkipNonInvoiceSubscription() throws Exception {
        String payload = TestDataLoader.loadWebhookPayload("webhook-event-not-invoice.json");
        String signature = "valid_signature";
        
        Event mockEvent = mock(Event.class);
        mockEvent.id = "event_not_invoice";
        mockEvent.subscription = "transfer";
        
        when(webhookEventRepository.existsByEventId(anyString())).thenReturn(false);
        
        try (var mockedStatic = mockStatic(Event.class)) {
            mockedStatic.when(() -> Event.parse(payload, signature, project))
                    .thenReturn(mockEvent);
            
            webhookService.processInvoiceEvent(payload, signature);
            
            // Deve salvar o evento mas não processar
            verify(webhookEventRepository, times(1)).save(any());
            verify(invoiceService, never()).handleInvoicePaid(any());
            verify(invoiceService, never()).handleInvoiceCredited(any(), any());
        }
    }

    @Test
    void shouldProcessPaidEventSuccessfully() throws Exception {
        String payload = TestDataLoader.loadWebhookPayload("webhook-event-paid.json");
        String signature = "valid_signature";
        
        Event mockEvent = mock(Event.class);
        mockEvent.id = "5926317121863680";
        mockEvent.subscription = "invoice";
        
        Invoice mockInvoice = TestDataLoader.loadInvoice("invoice-paid-no-discount.json");
        
        when(webhookEventRepository.existsByEventId(anyString())).thenReturn(false);
        
        try (var mockedStatic = mockStatic(Event.class)) {
            mockedStatic.when(() -> Event.parse(payload, signature, project))
                    .thenReturn(mockEvent);
            
            webhookService.processInvoiceEvent(payload, signature);
            
            // Deve salvar o evento e processar como paid
            verify(webhookEventRepository, atLeast(1)).save(any());
            verify(invoiceService, times(1)).handleInvoicePaid(any());
        }
    }

    @Test
    void shouldProcessCreditedEventSuccessfully() throws Exception {
        String payload = TestDataLoader.loadWebhookPayload("webhook-event-credited-no-fee.json");
        String signature = "valid_signature";
        
        Event mockEvent = mock(Event.class);
        mockEvent.id = "5363367168442368";
        mockEvent.subscription = "invoice";
        
        when(webhookEventRepository.existsByEventId(anyString())).thenReturn(false);
        
        try (var mockedStatic = mockStatic(Event.class)) {
            mockedStatic.when(() -> Event.parse(payload, signature, project))
                    .thenReturn(mockEvent);
            
            webhookService.processInvoiceEvent(payload, signature);
            
            // Deve salvar o evento e processar como credited
            verify(webhookEventRepository, atLeast(1)).save(any());
            verify(invoiceService, times(1)).handleInvoiceCredited(any(), any());
        }
    }

    @Test
    void shouldMarkEventAsFailedOnError() throws Exception {
        String payload = TestDataLoader.loadWebhookPayload("webhook-event-credited-no-fee.json");
        String signature = "valid_signature";
        
        Event mockEvent = mock(Event.class);
        mockEvent.id = "error_event";
        mockEvent.subscription = "invoice";
        
        when(webhookEventRepository.existsByEventId(anyString())).thenReturn(false);
        doThrow(new RuntimeException("Processing error"))
                .when(invoiceService).handleInvoiceCredited(any(), any());
        
        try (var mockedStatic = mockStatic(Event.class)) {
            mockedStatic.when(() -> Event.parse(payload, signature, project))
                    .thenReturn(mockEvent);
            
            assertThrows(RuntimeException.class, () -> 
                webhookService.processInvoiceEvent(payload, signature)
            );
            
            // Deve salvar o evento com erro
            verify(webhookEventRepository, atLeast(1)).save(argThat(entity -> 
                entity != null && !entity.getProcessed()
            ));
        }
    }

    @Test
    void shouldHandleUnmappedInvoiceType() throws Exception {
        String payload = TestDataLoader.loadWebhookPayload("webhook-event-invoice-created.json");
        String signature = "valid_signature";
        
        Event mockEvent = mock(Event.class);
        mockEvent.id = "event_created";
        mockEvent.subscription = "invoice";
        
        when(webhookEventRepository.existsByEventId(anyString())).thenReturn(false);
        
        try (var mockedStatic = mockStatic(Event.class)) {
            mockedStatic.when(() -> Event.parse(payload, signature, project))
                    .thenReturn(mockEvent);
            
            webhookService.processInvoiceEvent(payload, signature);
            
            // Tipo "created" não é mapeado (só paid e credited)
            verify(invoiceService, never()).handleInvoicePaid(any());
            verify(invoiceService, never()).handleInvoiceCredited(any(), any());
        }
    }
}
