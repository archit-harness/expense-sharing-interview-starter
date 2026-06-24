package com.architharness.expensesharing.group;

import com.architharness.expensesharing.user.UserResponse;
import java.time.Instant;
import java.util.List;

public record GroupResponse(
        Long id,
        String name,
        List<UserResponse> members,
        Instant createdAt
) {
    public static GroupResponse from(ExpenseGroup group) {
        return new GroupResponse(
                group.getId(),
                group.getName(),
                group.getMembers().stream()
                        .map(UserResponse::from)
                        .toList(),
                group.getCreatedAt()
        );
    }
}
