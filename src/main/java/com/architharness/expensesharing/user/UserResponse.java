package com.architharness.expensesharing.user;

import java.time.Instant;

public record UserResponse(
        Long id,
        String displayName,
        String email,
        Instant createdAt
) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getDisplayName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
