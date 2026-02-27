package stark.bank.challenge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import stark.bank.challenge.entity.WebhookEventEntity;

import java.util.Optional;

@Repository
public interface WebhookEventRepository extends JpaRepository<WebhookEventEntity, Long> {
    
    Optional<WebhookEventEntity> findByEventId(String eventId);
    
    boolean existsByEventId(String eventId);
}
