package com.emmanuel.biblegame.dtos.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordUpdateRequestDto(
        @NotBlank
        @Size(min = 6)
        String currentPassword,
        @NotBlank
        @Size(min = 6)
        String newPassword,
        @NotBlank
        @Size(min = 6)
        String confirmPassword
) {
}
