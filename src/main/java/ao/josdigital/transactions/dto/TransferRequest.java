package ao.josdigital.transactions.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank @Size(max = 24) String sourceAccount,
        @NotBlank @Size(max = 24) String destinationAccount,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
        @NotBlank @Pattern(regexp = "AOA|USD|EUR") String currency
) {}
