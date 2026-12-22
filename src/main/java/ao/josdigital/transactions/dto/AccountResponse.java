package ao.josdigital.transactions.dto;

import ao.josdigital.transactions.domain.Account;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(UUID id, String accountNumber, String ownerName,
                              BigDecimal balance, String currency, String status, Instant createdAt) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getOwnerName(),
                a.getBalance(), a.getCurrency(), a.getStatus().name(), a.getCreatedAt());
    }
}
