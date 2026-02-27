package stark.bank.challenge.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import stark.bank.challenge.exception.StarkBankTransferException;
import stark.bank.challenge.service.StarkBankService;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "Transfer management")
public class TransferController {

    private final StarkBankService starkBankService;

    @Operation(
            summary = "Create transfer",
            description = "Creates a transfer to Stark Bank account with specified amount"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transfer created successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createTransfer(@RequestParam Long amount) throws StarkBankTransferException {
        log.atInfo().setMessage("Received request to create transfer")
                .addKeyValue("amount", amount)
                .log();
        
        starkBankService.createTransfer(amount, UUID.randomUUID().toString(),"0000","zerarConta");
        
        log.atInfo().setMessage("Transfer created successfully")
                .addKeyValue("amount", amount)
                .log();
    }
}
