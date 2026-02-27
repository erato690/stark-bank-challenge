package stark.bank.challenge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import stark.bank.challenge.entity.TransferEntity;

import java.util.Optional;

@Repository
public interface TransferRepository extends JpaRepository<TransferEntity, Long> {
    
    Optional<TransferEntity> findByStarkTransferId(String starkTransferId);
    
    boolean existsByStarkTransferId(String starkTransferId);
}
