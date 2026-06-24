package com.architharness.expensesharing.expense;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record ExpenseRequest(
        @NotBlank(message = "description is required")
        @Size(max = 240, message = "description must be at most 240 characters")
        String description,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be at least 0.01")
        @Digits(integer = 10, fraction = 2, message = "amount must have at most 10 integer digits and 2 decimal places")
        BigDecimal amount,

        @NotNull(message = "paidByUserId is required")
        Long paidByUserId,

        @NotEmpty(message = "participantUserIds is required")
        List<@NotNull(message = "participant user id is required") Long> participantUserIds
) {
}
