package stark.bank.challenge.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DateFormatTest {

    @Test
    void testDateFormat() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX");
        String formattedDate = LocalDate.of(2023, 11, 6).atStartOfDay().atOffset(ZoneOffset.UTC).format(formatter);

        String expected = "2023-11-06T00:00:00.000Z";
        assertEquals(expected, formattedDate);
    }
}
