package ao.josdigital.transactions.service;

import ao.josdigital.transactions.domain.*;
import ao.josdigital.transactions.dto.*;
import ao.josdigital.transactions.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferService {
    private final AccountRepository accounts;
    private final FinancialTransactionRepository transactions;

    public TransferService(AccountRepository accounts, FinancialTransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 80) {
            throw new InvalidRequestException("A valid Idempotency-Key header (1-80 characters) is required");
        }

        var previous = transactions.findByIdempotencyKey(idempotencyKey);
        if (previous.isPresent()) {
            FinancialTransaction existing = previous.get();
            if (!existing.getSourceAccount().equals(request.sourceAccount())
                    || !existing.getDestinationAccount().equals(request.destinationAccount())
                    || existing.getAmount().compareTo(request.amount()) != 0
                    || !existing.getCurrency().equals(request.currency())) {
                throw new ConflictException("Idempotency key was already used with a different request");
            }
            return TransactionResponse.from(existing);
        }

        if (request.sourceAccount().equals(request.destinationAccount())) {
            throw new InvalidRequestException("Source and destination accounts must be different");
        }
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Transfer amount must be greater than zero");
        }

        // Lock accounts in deterministic order to reduce deadlock risk.
        String first = request.sourceAccount().compareTo(request.destinationAccount()) < 0
                ? request.sourceAccount() : request.destinationAccount();
        String second = first.equals(request.sourceAccount())
                ? request.destinationAccount() : request.sourceAccount();

        Account a = accounts.findByAccountNumberForUpdate(first)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + first));
        Account b = accounts.findByAccountNumberForUpdate(second)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + second));

        Account source = a.getAccountNumber().equals(request.sourceAccount()) ? a : b;
        Account destination = a.getAccountNumber().equals(request.destinationAccount()) ? a : b;

        if (source.getStatus() != AccountStatus.ACTIVE || destination.getStatus() != AccountStatus.ACTIVE) {
            throw new ConflictException("Both accounts must be active");
        }
        if (!source.getCurrency().equals(request.currency()) || !destination.getCurrency().equals(request.currency())) {
            throw new InvalidRequestException("Transfer currency must match both account currencies");
        }

        try {
            source.debit(request.amount());
        } catch (IllegalArgumentException ex) {
            throw new InsufficientFundsException("Insufficient funds in source account");
        }
        destination.credit(request.amount());

        FinancialTransaction transaction = transactions.save(new FinancialTransaction(
                "TX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(),
                request.sourceAccount(), request.destinationAccount(), request.amount(),
                request.currency(), idempotencyKey));
        return TransactionResponse.from(transaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponse find(String reference) {
        return TransactionResponse.from(transactions.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + reference)));
    }
}
