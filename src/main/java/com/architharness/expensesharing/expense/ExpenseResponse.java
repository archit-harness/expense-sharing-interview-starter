package com.architharness.expensesharing.expense;

import com.architharness.expensesharing.user.UserResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public record ExpenseResponse(
        Long id,
        Long groupId,
        String description,
        BigDecimal amount,
        UserResponse paidBy,
        List<UserResponse> participants,
        Instant createdAt
) {
    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getGroup().getId(),
                expense.getDescription(),
                expense.getAmount(),
                UserResponse.from(expense.getPaidBy()),
                expense.getParticipants().stream()
                        .sorted(Comparator.comparing(participant -> participant.getId()))
                        .map(UserResponse::from)
                        .toList(),
                expense.getCreatedAt()
        );
    }
}
