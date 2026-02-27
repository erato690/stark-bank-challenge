package stark.bank.challenge.mapper;

import com.starkbank.Invoice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import stark.bank.challenge.entity.InvoiceEntity;
import stark.bank.challenge.entity.InvoiceStatus;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceMapperTest {

    private InvoiceMapper invoiceMapper;

    @BeforeEach
    void setUp() {
        invoiceMapper = Mappers.getMapper(InvoiceMapper.class);
    }

    @Test
    void shouldMapInvoiceToEntity() throws Exception {
        HashMap<String, Object> data = new HashMap<>();
        data.put("amount", 87303959L);
        data.put("due", "2026-02-28T04:50:07.854112+00:00");
        data.put("taxId", "808.260.248-15");
        data.put("name", "Srta. Davi Lucca Lopes");
        data.put("expiration", 19080524);
        data.put("fine", 6.526877103888838);
        data.put("interest", 1.760686848722239);
        data.put("tags", new String[]{"payment", "invoice", "stark-bank"});

        Invoice invoice = new Invoice(data);
        
        // Simular valores retornados pela API
        invoice.id = "5826685387669504";
        invoice.fineAmount = 5697000L;
        invoice.interestAmount = 1537000L;
        invoice.discountAmount = 0L;
        invoice.fee = 0;
        invoice.status = "created";
        invoice.link = "https://challenge-rafael-dias.sandbox.starkbank.com/invoicelink/9842f3eda96f48a183bb3a6ca45634ff";
        invoice.pdf = "https://sandbox.api.starkbank.com/v2/invoice/9842f3eda96f48a183bb3a6ca45634ff.pdf";
        invoice.brcode = "00020101021226890014br.gov.bcb.pix";

        InvoiceEntity entity = invoiceMapper.toEntity(invoice);

        assertNotNull(entity);
        assertEquals("5826685387669504", entity.getStarkInvoiceId());
        assertEquals(87303959L, entity.getAmount());
        assertEquals("808.260.248-15", entity.getDocumentNumber());
        assertEquals("Srta. Davi Lucca Lopes", entity.getName());
        assertEquals(0, entity.getFee());
        assertNotNull(entity.getDue());
        assertEquals(6.526877103888838, entity.getFine());
        assertEquals(1.760686848722239, entity.getInterest());
        assertEquals(19080524, entity.getExpirationSeconds());
        assertEquals(5697000L, entity.getFineAmount());
        assertEquals(1537000L, entity.getInterestAmount());
        assertEquals(0L, entity.getDiscountAmount());
        assertEquals("payment,invoice,stark-bank", entity.getTags());
        assertEquals(InvoiceStatus.created, entity.getStatus());
        assertNotNull(entity.getLink());
        assertNotNull(entity.getPdf());
        assertNotNull(entity.getBarCode());
        assertNotNull(entity.getCreatedAt());
    }

    @Test
    void shouldHandleNullValues() throws Exception {
        HashMap<String, Object> data = new HashMap<>();
        data.put("amount", 1000L);
        data.put("taxId", "123.456.789-00");
        data.put("name", "Test");

        Invoice invoice = new Invoice(data);
        invoice.id = "123";
        invoice.status = "created";

        InvoiceEntity entity = invoiceMapper.toEntity(invoice);

        assertNotNull(entity);
        assertNull(entity.getFee());
        assertNull(entity.getFine());
        assertNull(entity.getInterest());
        assertNull(entity.getFineAmount());
        assertNull(entity.getInterestAmount());
        assertNull(entity.getDiscountAmount());
    }
}
