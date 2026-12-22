package ao.josdigital.transactions.repository;

import ao.josdigital.transactions.domain.FinancialTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, UUID> {
    Optional<FinancialTransaction> findByReference(String reference);
    Optional<FinancialTransaction> findByIdempotencyKey(String idempotencyKey);
    List<FinancialTransaction> findAllBySourceAccountOrDestinationAccountOrderByCreatedAtDesc(
            String sourceAccount, String destinationAccount);
}
