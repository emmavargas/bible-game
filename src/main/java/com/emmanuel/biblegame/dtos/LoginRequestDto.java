package com.emmanuel.biblegame.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginRequestDto {
    //@NotBlank
    //@Size(min=4, message = "El tamaño minimo del usuario es 6 caracteres")
    private String username;
    //@NotBlank
    //@Size(min=6, message = "El tamaño minimo de la contraseña es 6 caracteres")
    private String password;
}
