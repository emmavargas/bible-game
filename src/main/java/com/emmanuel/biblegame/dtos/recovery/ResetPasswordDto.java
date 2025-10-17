package com.emmanuel.biblegame.dtos.recovery;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordDto(
        @NotBlank
        String token,
        @NotBlank
        @Size(min = 6)
        String newPassword,
        @Size(min = 6)
        String confirmPassword
) {
}
