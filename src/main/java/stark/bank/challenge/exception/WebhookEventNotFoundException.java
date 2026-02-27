package stark.bank.challenge.exception;

public class WebhookEventNotFoundException extends RuntimeException {
    public WebhookEventNotFoundException(String message) {
        super(message);
    }
    
    public WebhookEventNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
