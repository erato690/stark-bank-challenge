package stark.bank.challenge.service;

import com.starkbank.Invoice;
import net.datafaker.Faker;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@Service
public class GenerateDataService {

    private final Random random = new Random();
    private final Faker faker = new Faker(new Locale("pt-BR"));
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX");

    private String formatDate(OffsetDateTime dateTime) {
        OffsetDateTime utc = dateTime.atZoneSameInstant(ZoneOffset.UTC).toOffsetDateTime();
        return utc.format(FORMATTER).replace("Z", "+00:00");
    }

    public Invoice invoiceRandom() throws Exception {
        Long amount = (long) faker.number().numberBetween(10000, 100000);
        OffsetDateTime dueDate = OffsetDateTime.now().plusDays(2);

        HashMap<String, Object> data = new HashMap<>();
        data.put("amount", amount);
        data.put("due", formatDate(dueDate));
        data.put("taxId", faker.cpf().valid());
        data.put("name", faker.name().fullName());
        data.put("expiration", faker.number().numberBetween(5097600, 100000000));
        data.put("fine", 2.0 + random.nextDouble() * 5.0);
        data.put("interest", 1.0 + random.nextDouble());
        data.put("descriptions", generateDescriptions(amount));
        data.put("tags", generateTags());

        // Discounts são opcionais (50% de chance)
        if (random.nextBoolean()) {
            data.put("discounts", generateDiscounts(dueDate));
        }

        return new Invoice(data);
    }

    private List<HashMap<String, Object>> generateDescriptions(Long totalAmount) {
        List<HashMap<String, Object>> descriptions = new ArrayList<>();

        String[] products = {
                faker.dcComics().hero(),
                faker.superMario().characters(),
                faker.spongebob().characters(),
                faker.heyArnold().characters(),
                faker.freshPrinceOfBelAir().characters()
        };

        int numProducts = random.nextInt(2) + 1;
        Long remainingAmount = totalAmount;

        for (int i = 0; i < numProducts; i++) {
            Long productAmount;
            if (i == numProducts - 1) {
                productAmount = remainingAmount;
            } else {
                productAmount = remainingAmount / (numProducts - i);
                remainingAmount -= productAmount;
            }

            HashMap<String, Object> description = new HashMap<>();
            description.put("key", products[random.nextInt(products.length)]);
            description.put("value", String.format("R$ %.2f", productAmount / 100.0));
            descriptions.add(description);
        }

        return descriptions;
    }

    private List<HashMap<String, Object>> generateDiscounts(OffsetDateTime dueDate) {
        List<HashMap<String, Object>> discounts = new ArrayList<>();

        HashMap<String, Object> discount1 = new HashMap<>();
        discount1.put("percentage", 5.0);
        discount1.put("due", formatDate(dueDate.minusDays(1)));
        discounts.add(discount1);

        HashMap<String, Object> discount2 = new HashMap<>();
        discount2.put("percentage", 2.5);
        discount2.put("due", formatDate(dueDate));
        discounts.add(discount2);

        return discounts;
    }

    private String[] generateTags() {
        String[][] tagOptions = {
                {"rafael-dias", "sandbox", "challenge"},
                {"payment", "invoice", "stark-bank"},
                {"automated", "random", "generated"}
        };

        return tagOptions[random.nextInt(tagOptions.length)];
    }
}
