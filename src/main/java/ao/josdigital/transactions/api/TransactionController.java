package ao.josdigital.transactions.api;

import ao.josdigital.transactions.dto.*;
import ao.josdigital.transactions.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransferService service;
    public TransactionController(TransferService service) { this.service = service; }

    @PostMapping("/transfers")
    public ResponseEntity<TransactionResponse> transfer(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.transfer(request, idempotencyKey));
    }

    @GetMapping("/{reference}")
    public TransactionResponse find(@PathVariable String reference) {
        return service.find(reference);
    }
}
