package stark.bank.challenge.service;

import com.starkbank.Invoice;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class GenerateDataServiceTest {

    private final GenerateDataService generateDataService = new GenerateDataService();
    private static final Pattern DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{6}\\+00:00");

    @RepeatedTest(10)
    void shouldGenerateInvoiceWithDescriptionsSumEqualToAmount() throws Exception {
        Invoice invoice = generateDataService.invoiceRandom();

        assertNotNull(invoice);
        assertNotNull(invoice.amount);
        assertNotNull(invoice.descriptions);

        Long totalAmount = invoice.amount.longValue();
        
        long sumDescriptions = invoice.descriptions.stream()
                .mapToLong(desc -> Math.round(Double.parseDouble(desc.value.replace("R$ ", "").replace(",", ".")) * 100))
                .sum();

        assertEquals(totalAmount, sumDescriptions, 
                "Sum of descriptions should equal total amount");
    }

    @Test
    void shouldGenerateValidInvoiceData() throws Exception {
        Invoice invoice = generateDataService.invoiceRandom();

        assertNotNull(invoice.amount);
        assertNotNull(invoice.taxId);
        assertNotNull(invoice.name);
        assertNotNull(invoice.due);
        assertNotNull(invoice.expiration);
        assertNotNull(invoice.fine);
        assertNotNull(invoice.interest);
        assertNotNull(invoice.descriptions);
        assertNotNull(invoice.tags);

        assertTrue(((Number) invoice.amount).longValue() >= 10000);
        assertTrue(((Number) invoice.amount).longValue() <= 100000000);
    }

    @Test
    void shouldGenerateDateInCorrectFormat() throws Exception {
        Invoice invoice = generateDataService.invoiceRandom();

        assertNotNull(invoice.due);
        assertTrue(DATE_PATTERN.matcher(invoice.due).matches(), 
                "Due date should match format yyyy-MM-dd'T'HH:mm:ss.SSSSSS+00:00");

        if (invoice.discounts != null && !invoice.discounts.isEmpty()) {
            invoice.discounts.forEach(discount -> {
                assertNotNull(discount.due);
                assertTrue(DATE_PATTERN.matcher(discount.due).matches(),
                        "Discount due date should match format yyyy-MM-dd'T'HH:mm:ss.SSSSSS+00:00");
            });
        }
    }

    @Test
    void shouldGenerateDiscountDatesInFuture() throws Exception {
        Invoice invoice = generateDataService.invoiceRandom();

        if (invoice.discounts != null && !invoice.discounts.isEmpty()) {
            invoice.discounts.forEach(discount -> {
                assertTrue(discount.due.compareTo(invoice.due) < 0,
                        "Discount due date should be before or equal to invoice due date");
            });
        }
    }
}
