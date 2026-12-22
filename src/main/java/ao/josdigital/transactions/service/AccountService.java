package ao.josdigital.transactions.service;

import ao.josdigital.transactions.domain.Account;
import ao.josdigital.transactions.dto.*;
import ao.josdigital.transactions.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        String number;
        do {
            number = "AO" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
        } while (accounts.existsByAccountNumber(number));

        String currency = request.currency() == null ? "AOA" : request.currency();
        Account account = accounts.save(new Account(number, request.ownerName(),
                request.initialBalance(), currency));
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public AccountResponse find(String number) {
        return AccountResponse.from(accounts.findByAccountNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + number)));
    }
}
