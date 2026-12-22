package ao.josdigital.transactions.service;

import ao.josdigital.transactions.domain.Account;
import ao.josdigital.transactions.dto.TransferRequest;
import ao.josdigital.transactions.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TransferServiceTest {

    @Autowired AccountRepository accounts;
    @Autowired FinancialTransactionRepository transactions;
    @Autowired TransferService transferService;

    @Test
    void transfersMoneyAndPersistsTransaction() {
        accounts.save(new Account("AO-SOURCE-0001", "Alice", new BigDecimal("50000.00"), "AOA"));
        accounts.save(new Account("AO-DEST-0001", "Bob", new BigDecimal("10000.00"), "AOA"));

        var result = transferService.transfer(
                new TransferRequest("AO-SOURCE-0001", "AO-DEST-0001", new BigDecimal("15000.00"), "AOA"),
                "test-idempotency-001");

        assertThat(accounts.findByAccountNumber("AO-SOURCE-0001").orElseThrow().getBalance())
                .isEqualByComparingTo("35000.00");
        assertThat(accounts.findByAccountNumber("AO-DEST-0001").orElseThrow().getBalance())
                .isEqualByComparingTo("25000.00");
        assertThat(result.status()).isEqualTo("COMPLETED");
        assertThat(transactions.findByIdempotencyKey("test-idempotency-001")).isPresent();
    }

    @Test
    void rejectsTransferWhenBalanceIsInsufficient() {
        accounts.save(new Account("AO-SOURCE-0002", "Alice", new BigDecimal("500.00"), "AOA"));
        accounts.save(new Account("AO-DEST-0002", "Bob", new BigDecimal("100.00"), "AOA"));

        assertThatThrownBy(() -> transferService.transfer(
                new TransferRequest("AO-SOURCE-0002", "AO-DEST-0002", new BigDecimal("600.00"), "AOA"),
                "test-idempotency-002"))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void sameIdempotencyKeyReturnsOriginalTransactionWithoutDebitingAgain() {
        accounts.save(new Account("AO-SOURCE-0003", "Alice", new BigDecimal("50000.00"), "AOA"));
        accounts.save(new Account("AO-DEST-0003", "Bob", new BigDecimal("0.00"), "AOA"));
        var request = new TransferRequest("AO-SOURCE-0003", "AO-DEST-0003",
                new BigDecimal("1000.00"), "AOA");

        var first = transferService.transfer(request, "repeat-key-003");
        var second = transferService.transfer(request, "repeat-key-003");

        assertThat(second.reference()).isEqualTo(first.reference());
        assertThat(accounts.findByAccountNumber("AO-SOURCE-0003").orElseThrow().getBalance())
                .isEqualByComparingTo("49000.00");
        assertThat(transactions.count()).isEqualTo(1);
    }

    @Test
    void rejectsReusingIdempotencyKeyWithDifferentPayload() {
        accounts.save(new Account("AO-SOURCE-0004", "Alice", new BigDecimal("50000.00"), "AOA"));
        accounts.save(new Account("AO-DEST-0004", "Bob", new BigDecimal("0.00"), "AOA"));
        transferService.transfer(new TransferRequest("AO-SOURCE-0004", "AO-DEST-0004",
                new BigDecimal("1000.00"), "AOA"), "repeat-key-004");

        assertThatThrownBy(() -> transferService.transfer(new TransferRequest("AO-SOURCE-0004", "AO-DEST-0004",
                new BigDecimal("2000.00"), "AOA"), "repeat-key-004"))
                .isInstanceOf(ConflictException.class);
    }
}
