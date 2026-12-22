package ao.josdigital.transactions.api;

import ao.josdigital.transactions.dto.*;
import ao.josdigital.transactions.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService service;
    public AccountController(AccountService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse find(@PathVariable String accountNumber) {
        return service.find(accountNumber);
    }
}
