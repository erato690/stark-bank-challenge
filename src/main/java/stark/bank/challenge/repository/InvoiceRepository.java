package stark.bank.challenge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import stark.bank.challenge.entity.InvoiceEntity;

import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {
    
    Optional<InvoiceEntity> findByStarkInvoiceId(String starkInvoiceId);
    
    boolean existsByStarkInvoiceId(String starkInvoiceId);
}
