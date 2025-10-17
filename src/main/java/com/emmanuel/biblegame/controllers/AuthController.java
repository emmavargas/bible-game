package com.emmanuel.biblegame.controllers;

import com.emmanuel.biblegame.dtos.ApiErrorDto;
import com.emmanuel.biblegame.dtos.LoginRequestDto;
import com.emmanuel.biblegame.dtos.recovery.ResetPasswordDto;
import com.emmanuel.biblegame.dtos.recovery.ResetPasswordEmailDto;
import com.emmanuel.biblegame.security.JpaUserDetailsService;
import com.emmanuel.biblegame.security.JwtUtils;
import com.emmanuel.biblegame.services.EmailService;
import com.emmanuel.biblegame.services.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JpaUserDetailsService jpaUserDetailsService;
    private final JwtUtils jwtUtils;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JpaUserDetailsService jpaUserDetailsService, JwtUtils jwtUtils, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jpaUserDetailsService = jpaUserDetailsService;
        this.jwtUtils = jwtUtils;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDto loginRequestDto, HttpServletResponse response) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername(), loginRequestDto.getPassword()));
            UserDetails userDetails = jpaUserDetailsService.loadUserByUsername(loginRequestDto.getUsername());
            String token = jwtUtils.generateToken(userDetails);


            Cookie jwtCookie = new Cookie("jwt", token);
            jwtCookie.setMaxAge(60 * 60 * 24);
            jwtCookie.setPath("/");
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(true);
            response.addCookie(jwtCookie);


            Map<String, String> responseBody = Map.of("message", "login successful", "username", loginRequestDto.getUsername());
            return ResponseEntity.ok().body(responseBody);
        } catch (BadCredentialsException e) {
            ApiErrorDto apiErrorDto = new ApiErrorDto();
            apiErrorDto.setTimestamp(java.time.LocalDateTime.now());
            apiErrorDto.setStatus(HttpStatus.BAD_REQUEST.value());
            apiErrorDto.setError("user o password incorrect");
            apiErrorDto.setDetails(Map.of("login", "Usuario o contraseña incorrectos"));
            return ResponseEntity.badRequest().body(apiErrorDto);
        }

    }


    @GetMapping("/check")
    public ResponseEntity<?> checkLogin(@CookieValue(name = "jwt", required = false) String token) {
        if (token == null || token.isEmpty()) {
            // No hay cookie → no logueado
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "No autenticado"));
        }

        try {
            String username = jwtUtils.getClaims(token).getSubject();
            UserDetails userDetails = jpaUserDetailsService.loadUserByUsername(username);

            if (jwtUtils.validateToken(token)) {
                return ResponseEntity.ok(Map.of("message", "Autenticado", "username", username));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Token inválido"));
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Token inválido"));
        }
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ResetPasswordEmailDto resetPasswordEmailDto) {
        userService.sendEmailResetPassword(resetPasswordEmailDto.email());
        return ResponseEntity.ok(Map.of("message", "Si el correo está registrado, se ha enviado un email para restablecer la contraseña"));
    }
    @GetMapping("/validation-recovery")
    public ResponseEntity<?> validateTokenRecovery(@RequestParam(name = "token") String token){
        if(jwtUtils.validateToken(token)){
            Map<String,String> response = new HashMap<>();
            response.put("message", "Token valido");
            response.put("email", jwtUtils.getClaims(token).getSubject());
            return ResponseEntity.ok(response);
        }else{
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Token inválido o expirado"));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> recoveryPassword(@RequestBody ResetPasswordDto resetPasswordDto) {
        String token = resetPasswordDto.token();
        if (!jwtUtils.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Token inválido o expirado"));
        }
        userService.resetPassword(token, resetPasswordDto.newPassword(), resetPasswordDto.confirmPassword());
        return ResponseEntity.ok(Map.of("message", "Contraseña actualizada correctamente para el email: "));
    }
}
