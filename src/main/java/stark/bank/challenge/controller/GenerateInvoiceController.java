package stark.bank.challenge.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import stark.bank.challenge.exception.InvoiceCreateException;
import stark.bank.challenge.service.InvoiceService;

@Slf4j
@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Invoice generation and management")
public class GenerateInvoiceController {

    private final InvoiceService invoiceService;

    @Operation(
            summary = "Generate random invoices",
            description = "Generates 8 to 12 random invoices and sends them to Stark Bank API"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Invoices generated successfully"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "Error communicating with Stark Bank API",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public void generateInvoices() throws InvoiceCreateException {
        log.atInfo().setMessage("Received request to generate invoices").log();
        invoiceService.createRandomInvoices();
        log.atInfo().setMessage("Invoices generated successfully").log();
    }
}
