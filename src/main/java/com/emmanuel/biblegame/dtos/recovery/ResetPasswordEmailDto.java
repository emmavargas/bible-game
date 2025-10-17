package com.emmanuel.biblegame.dtos.recovery;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordEmailDto(
        @Email
        @NotBlank
        String email
) {
}
