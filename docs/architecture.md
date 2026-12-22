# Architecture Notes

## Main components

- `AccountController`: HTTP interface for account operations.
- `TransactionController`: HTTP interface for transfers and transaction lookup.
- `AccountService`: account creation and retrieval.
- `TransferService`: transactional transfer use case.
- `AccountRepository`: account persistence and pessimistic row locking.
- `FinancialTransactionRepository`: transaction and idempotency lookup.
- `ApiExceptionHandler`: maps domain and validation errors to HTTP responses.

## Transfer consistency

A transfer is executed inside a Spring `@Transactional` method. The source and destination account rows are locked with `PESSIMISTIC_WRITE` in deterministic account-number order. This reduces the risk of lost updates and deadlocks when transfers touch the same accounts.

The debit, credit, and transaction insert share one transaction boundary. If a business exception is thrown, Spring rolls back the transaction.

## Idempotency

The idempotency key is stored under a unique database constraint. A repeated request with the same key and same payload returns the original transaction. A different payload using the same key is rejected.

The current implementation handles sequential retries. Simultaneous first-time requests with the same key can still race at the unique constraint. A production implementation should use a dedicated idempotency table with an atomic claim/processing state and deterministic collision recovery, backed by integration tests on MySQL.

## Security boundary

HTTP Basic and an in-memory operator account are provided only for local demonstration. The current roles are coarse-grained and do not implement customer ownership or per-account authorization. Do not deploy this configuration as a real financial service.
