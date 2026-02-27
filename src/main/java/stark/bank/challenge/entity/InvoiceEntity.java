package stark.bank.challenge.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "invoices", indexes = {
    @Index(name = "idx_stark_invoice_id", columnList = "stark_invoice_id"),
    @Index(name = "idx_status", columnList = "status")
})
public class InvoiceEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "stark_invoice_id", unique = true, nullable = false, length = 255)
    private String starkInvoiceId;
    
    @Column(name = "amount", nullable = false)
    private Long amount;
    
    @Column(name = "nominal_amount")
    private Long nominalAmount;
    
    @Column(name = "document_number", nullable = false, length = 30)
    private String documentNumber;
    
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "fee")
    private Integer fee;

    @Column(name = "due", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime due;

    @Column(name = "payment_due", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime paymentDue;

    @Column(name = "fine")
    private Double fine;

    @Column(name = "interest")
    private Double interest;

    @Column(name = "expiration_seconds")
    private Integer expirationSeconds;

    @Column(name = "fine_amount")
    private Long fineAmount;

    @Column(name = "interest_amount")
    private Long interestAmount;

    @Column(name = "discount_amount")
    private Long discountAmount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "splits", columnDefinition = "jsonb")
    private List<Splits> splits;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "discounts", columnDefinition = "jsonb")
    private List<Discounts> discounts;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "products_descriptions", columnDefinition = "jsonb")
    private List<ProductsDescription> productsDescriptions;

    @Column(name = "tags", columnDefinition = "TEXT")
    private String tags;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private InvoiceStatus status;
    
    @Column(name = "link", columnDefinition = "TEXT")
    private String link;
    
    @Column(name = "pdf", columnDefinition = "TEXT")
    private String pdf;

    @Column(name = "bar_code", columnDefinition = "TEXT")
    private String barCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Data
    public static class Splits {
        private String receiverId;
        private Long amount;
    }

    @Data
    public static class Discounts {
        private Double percentage;
        private OffsetDateTime due;
    }

    @Data
    public static class ProductsDescription {
        private String key;
        private String value;
    }
}

