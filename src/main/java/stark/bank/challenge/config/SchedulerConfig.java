package stark.bank.challenge.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import stark.bank.challenge.service.InvoiceService;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Configuration
@EnableScheduling
@Profile("local")
@RequiredArgsConstructor
public class SchedulerConfig {

    private final InvoiceService invoiceService;
    private LocalDateTime startTime;

    @Scheduled(fixedRate = 10800000) // 3 horas em milissegundos
    public void generateInvoices() {
        if (startTime == null) {
            startTime = LocalDateTime.now();
            log.atInfo().setMessage("Scheduler started").log();
        }

        Duration elapsed = Duration.between(startTime, LocalDateTime.now());
        
        if (elapsed.toHours() >= 24) {
            log.atInfo().setMessage("24 hours completed, stopping scheduler").log();
            return;
        }

        try {
            log.atInfo().setMessage("Generating invoices via scheduler")
                    .addKeyValue("elapsedHours", elapsed.toHours())
                    .log();
            
            invoiceService.createRandomInvoices();
            
            log.atInfo().setMessage("Invoices generated successfully via scheduler").log();
        } catch (Exception e) {
            log.atError().setMessage("Failed to generate invoices via scheduler")
                    .setCause(e)
                    .log();
        }
    }
}
