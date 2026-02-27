package stark.bank.challenge.mapper;

import com.starkbank.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import stark.bank.challenge.entity.InvoiceEntity;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "starkInvoiceId", source = "id")
    @Mapping(target = "amount", source = "amount", qualifiedByName = "numberToLong")
    @Mapping(target = "documentNumber", source = "taxId")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "fee", source = "fee", qualifiedByName = "numberToInteger")
    @Mapping(target = "due", source = "due", qualifiedByName = "stringToOffsetDateTime")
    @Mapping(target = "fine", source = "fine", qualifiedByName = "numberToDouble")
    @Mapping(target = "interest", source = "interest", qualifiedByName = "numberToDouble")
    @Mapping(target = "expirationSeconds", source = "expiration", qualifiedByName = "numberToInteger")
    @Mapping(target = "fineAmount", source = "fineAmount", qualifiedByName = "numberToLong")
    @Mapping(target = "interestAmount", source = "interestAmount", qualifiedByName = "numberToLong")
    @Mapping(target = "discountAmount", source = "discountAmount", qualifiedByName = "numberToLong")
    @Mapping(target = "splits", ignore = true)
    @Mapping(target = "discounts", ignore = true)
    @Mapping(target = "productsDescriptions", ignore = true)
    @Mapping(target = "tags", source = "tags", qualifiedByName = "arrayToString")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "link", source = "link")
    @Mapping(target = "pdf", source = "pdf")
    @Mapping(target = "barCode", source = "brcode")
    @Mapping(target = "nominalAmount", source = "nominalAmount", qualifiedByName = "numberToLong")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "paymentDue", ignore = true)
    InvoiceEntity toEntity(Invoice invoice);

    @Named("numberToLong")
    default Long numberToLong(Number number) {
        return number != null ? number.longValue() : null;
    }

    @Named("numberToInteger")
    default Integer numberToInteger(Number number) {
        return number != null ? number.intValue() : null;
    }

    @Named("numberToDouble")
    default Double numberToDouble(Number number) {
        return number != null ? number.doubleValue() : null;
    }

    @Named("stringToOffsetDateTime")
    default OffsetDateTime stringToOffsetDateTime(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(dateString, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (Exception e) {
            return null;
        }
    }

    @Named("arrayToString")
    default String arrayToString(String[] tags) {
        if (tags == null || tags.length == 0) {
            return null;
        }
        return Arrays.stream(tags).collect(Collectors.joining(","));
    }
}
