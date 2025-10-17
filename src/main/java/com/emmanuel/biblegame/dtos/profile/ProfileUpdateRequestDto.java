package com.emmanuel.biblegame.dtos.profile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequestDto(
        @NotBlank
        @Size(min =2)
        String name,
        @NotBlank
        @Size(min =2)
        String lastname,
        @NotBlank
        @Size(min =6)
        String username
) {}
