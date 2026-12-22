package ao.josdigital.transactions.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank @Size(max = 120) String ownerName,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal initialBalance,
        @Pattern(regexp = "AOA|USD|EUR", message = "Supported currencies: AOA, USD, EUR") String currency
) {}
