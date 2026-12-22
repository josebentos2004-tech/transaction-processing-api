package ao.josdigital.transactions.dto;

import ao.josdigital.transactions.domain.FinancialTransaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(UUID id, String reference, String sourceAccount,
                                  String destinationAccount, BigDecimal amount, String currency,
                                  String status, Instant createdAt) {
    public static TransactionResponse from(FinancialTransaction t) {
        return new TransactionResponse(t.getId(), t.getReference(), t.getSourceAccount(),
                t.getDestinationAccount(), t.getAmount(), t.getCurrency(),
                t.getStatus().name(), t.getCreatedAt());
    }
}
