package stark.bank.challenge.service;

import com.starkbank.Invoice;
import com.starkbank.Project;
import com.starkbank.Transfer;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import stark.bank.challenge.config.StarkBankConfig;
import stark.bank.challenge.exception.StarkBankApiException;
import stark.bank.challenge.exception.StarkBankTransferException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class StarkBankService {

    private final Project project;
    private final StarkBankConfig config;

    public List<Invoice> createInvoices(@NotNull List<Invoice> invoices) throws StarkBankApiException {
        log.atInfo().setMessage("Creating invoices on Stark Bank")
                .addKeyValue("count", invoices.size())
                .log();

        try {
            List<Invoice> invoicesCreated = Invoice.create(invoices, project);

            log.atInfo().setMessage("Invoices created on Stark Bank")
                    .addKeyValue("size", invoicesCreated.size())
                    .log();

            return invoicesCreated;

        } catch (Exception e) {
            log.atError().setMessage("Error creating invoices on Stark Bank")
                    .setCause(e)
                    .log();
            throw new StarkBankApiException("Error creating invoices on Stark Bank", e);
        }
    }

    public Transfer createTransfer(long amount,String externalId,String invoiceId, String invoiceName) throws StarkBankTransferException {
        log.atInfo().setMessage("Creating transfer")
                .addKeyValue("amount", amount)
                .log();

        try {
            var transferConfig = config.getTransfer();
            
            List<Transfer> transfers = new ArrayList<>();
            List<Transfer.Rule> rules = new ArrayList<>();
            rules.add(new Transfer.Rule("resendingLimit", 5));

            HashMap<String, Object> data = new HashMap<>();
            data.put("amount", amount);
            data.put("bankCode", transferConfig.getBankCode());
            data.put("branchCode", transferConfig.getBranchCode());
            data.put("accountNumber", transferConfig.getAccountNumber());
            data.put("taxId", transferConfig.getTaxId());
            data.put("name", transferConfig.getName());
            data.put("externalId", externalId);
            data.put("tags", new String[]{invoiceName, String.format("invoice/%s", invoiceId)});
            data.put("rules", rules);
            transfers.add(new Transfer(data));

            var responseTransfer = Transfer.create(transfers, project);

            log.atInfo().setMessage("Transfer created")
                    .addKeyValue("transferId",responseTransfer.getFirst().id)
                    .log();

            return responseTransfer.getFirst();

        } catch (Exception e) {
            log.atError().setMessage("Error creating transfer")
                    .setCause(e)
                    .log();
            throw new StarkBankTransferException("Error creating transfer", e);
        }
    }
}
