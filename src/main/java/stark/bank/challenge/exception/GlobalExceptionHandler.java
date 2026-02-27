package stark.bank.challenge.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvoiceCreateException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ProblemDetail handleInvoiceCreateException(InvoiceCreateException ex) {
        log.atError().setMessage("Invoice creation failed")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Failed to create invoices. Please try again later."
        );
        problemDetail.setTitle("Invoice Creation Error");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/invoice-creation"));
        
        return problemDetail;
    }

    @ExceptionHandler(StarkBankApiException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ProblemDetail handleStarkBankApiException(StarkBankApiException ex) {
        log.atError().setMessage("Stark Bank API error")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_GATEWAY,
                "Error communicating with Stark Bank API. Please try again later."
        );
        problemDetail.setTitle("External API Error");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/api-error"));
        
        return problemDetail;
    }

    @ExceptionHandler(InvoiceProcessingException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ProblemDetail handleInvoiceProcessingException(InvoiceProcessingException ex) {
        log.atError().setMessage("Invoice processing failed")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Failed to process invoice. Please check the data and try again."
        );
        problemDetail.setTitle("Invoice Processing Error");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/invoice-processing"));
        
        return problemDetail;
    }

    @ExceptionHandler(StarkBankTransferException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ProblemDetail handleStarkBankTransferException(StarkBankTransferException ex) {
        log.atError().setMessage("Transfer failed")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Failed to create transfer. Please try again later."
        );
        problemDetail.setTitle("Transfer Error");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/transfer"));
        
        return problemDetail;
    }

    @ExceptionHandler(WebhookValidationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ProblemDetail handleWebhookValidationException(WebhookValidationException ex) {
        log.atError().setMessage("Webhook validation failed")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Invalid webhook signature."
        );
        problemDetail.setTitle("Webhook Validation Error");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/webhook-validation"));
        
        return problemDetail;
    }

    @ExceptionHandler(InvoiceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleInvoiceNotFoundException(InvoiceNotFoundException ex) {
        log.atError().setMessage("Invoice not found")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setTitle("Invoice Not Found");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/invoice-not-found"));
        
        return problemDetail;
    }

    @ExceptionHandler(WebhookEventNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleWebhookEventNotFoundException(WebhookEventNotFoundException ex) {
        log.atError().setMessage("Webhook event not found")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setTitle("Webhook Event Not Found");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/webhook-event-not-found"));
        
        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ProblemDetail handleGenericException(Exception ex) {
        log.atError().setMessage("Unexpected error occurred")
                .setCause(ex)
                .log();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please contact support."
        );
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setType(URI.create("https://api.starkbank.com/errors/internal"));
        
        return problemDetail;
    }
}
