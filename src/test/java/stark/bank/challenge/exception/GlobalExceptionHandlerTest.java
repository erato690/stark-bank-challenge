package stark.bank.challenge.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldHandleInvoiceCreateException() {
        InvoiceCreateException ex = new InvoiceCreateException("Test error");

        ProblemDetail result = handler.handleInvoiceCreateException(ex);

        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), result.getStatus());
        assertEquals("Invoice Creation Error", result.getTitle());
        assertNotNull(result.getDetail());
    }

    @Test
    void shouldHandleStarkBankApiException() {
        StarkBankApiException ex = new StarkBankApiException("API error");

        ProblemDetail result = handler.handleStarkBankApiException(ex);

        assertNotNull(result);
        assertEquals(HttpStatus.BAD_GATEWAY.value(), result.getStatus());
        assertEquals("External API Error", result.getTitle());
    }

    @Test
    void shouldHandleInvoiceProcessingException() {
        InvoiceProcessingException ex = new InvoiceProcessingException("Processing error");

        ProblemDetail result = handler.handleInvoiceProcessingException(ex);

        assertNotNull(result);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), result.getStatus());
        assertEquals("Invoice Processing Error", result.getTitle());
    }

    @Test
    void shouldHandleStarkBankTransferException() {
        StarkBankTransferException ex = new StarkBankTransferException("Transfer error");

        ProblemDetail result = handler.handleStarkBankTransferException(ex);

        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), result.getStatus());
        assertEquals("Transfer Error", result.getTitle());
    }

    @Test
    void shouldHandleWebhookValidationException() {
        WebhookValidationException ex = new WebhookValidationException("Invalid signature");

        ProblemDetail result = handler.handleWebhookValidationException(ex);

        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED.value(), result.getStatus());
        assertEquals("Webhook Validation Error", result.getTitle());
    }

    @Test
    void shouldHandleGenericException() {
        Exception ex = new Exception("Unexpected error");

        ProblemDetail result = handler.handleGenericException(ex);

        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), result.getStatus());
        assertEquals("Internal Server Error", result.getTitle());
    }
}
