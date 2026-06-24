package com.architharness.expensesharing.group;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record GroupRequest(
        @NotBlank(message = "name is required")
        @Size(max = 160, message = "name must be at most 160 characters")
        String name,

        @NotEmpty(message = "memberIds is required")
        List<@NotNull(message = "member id is required") Long> memberIds
) {
}
