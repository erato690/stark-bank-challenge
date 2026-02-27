package stark.bank.challenge.service;

import com.starkbank.Invoice;
import com.starkbank.Project;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import stark.bank.challenge.exception.StarkBankApiException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StarkBankServiceTest {

    @Mock
    private Project project;

    @InjectMocks
    private StarkBankService starkBankService;

    @Test
    void shouldCreateInvoicesSuccessfully() throws Exception {
        Invoice mockInvoice = mock(Invoice.class);
        mockInvoice.id = "123";
        mockInvoice.amount = 10000L;
        
        List<Invoice> inputInvoices = List.of(mockInvoice);

        try (var mockedStatic = mockStatic(Invoice.class)) {
            mockedStatic.when(() -> Invoice.create(anyList(), any(Project.class)))
                    .thenReturn(inputInvoices);

            List<Invoice> result = starkBankService.createInvoices(inputInvoices);

            assertNotNull(result);
            assertEquals(1, result.size());
            mockedStatic.verify(() -> Invoice.create(anyList(), any(Project.class)), times(1));
        }
    }

    @Test
    void shouldThrowStarkBankApiExceptionWhenApiFails() {
        Invoice mockInvoice = mock(Invoice.class);
        List<Invoice> inputInvoices = List.of(mockInvoice);

        try (var mockedStatic = mockStatic(Invoice.class)) {
            mockedStatic.when(() -> Invoice.create(anyList(), any(Project.class)))
                    .thenThrow(new RuntimeException("API Error"));

            assertThrows(StarkBankApiException.class, 
                    () -> starkBankService.createInvoices(inputInvoices));
        }
    }
}
