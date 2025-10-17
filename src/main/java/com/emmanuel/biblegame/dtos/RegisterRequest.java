package com.emmanuel.biblegame.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    @NotBlank
    @Size(min = 4, max = 20, message = "El tamaño minimo del usuario es 4 caracteres y maximo 20")
    private String username;
    @NotBlank
    @Size(min = 6, max = 30 , message = "El tamaño minimo de la contraseña es 6 caracteres")
    private String password;
    @NotBlank
    @Size(min = 6, max = 30)
    private String confirmPassword;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @Size(min = 3, message = "El tamaño minimo del nombre es 3 caracteres")
    private String name;
    @NotBlank
    @Size(min = 3, message = "El tamaño minimo del apellido es 3 caracteres")
    private String lastname;

}
