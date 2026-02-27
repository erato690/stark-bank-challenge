package stark.bank.challenge.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "transfers", indexes = {
    @Index(name = "idx_stark_transfer_id", columnList = "stark_transfer_id", unique = true),
    @Index(name = "idx_invoice_id", columnList = "invoice_id")
})
public class TransferEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "stark_transfer_id", unique = true, nullable = false)
    private String starkTransferId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private InvoiceEntity invoice;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "webhook_event_id")
    private WebhookEventEntity webhookEvent;
    
    @Column(name = "amount", nullable = false)
    private Long amount;
    
    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "external_id", nullable = false, length = 255, unique = true)
    private String externalId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response", nullable = false, columnDefinition = "jsonb")
    private String response;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
