package stark.bank.challenge.util;

import com.google.gson.Gson;
import com.starkbank.Invoice;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestDataLoader {

    private static final Gson gson = new Gson();
    private static final String BASE_PATH = "src/test/resources/webhooks/";

    public static Invoice loadInvoice(String filename) throws IOException {
        String json = Files.readString(Paths.get(BASE_PATH + filename));
        return gson.fromJson(json, Invoice.class);
    }

    public static String loadWebhookPayload(String filename) throws IOException {
        return Files.readString(Paths.get(BASE_PATH + filename));
    }
}
