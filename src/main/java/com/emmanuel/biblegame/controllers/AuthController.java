package com.emmanuel.biblegame.controllers;

import com.emmanuel.biblegame.dtos.LoginRequestDto;
import com.emmanuel.biblegame.dtos.RegisterRequest;
import com.emmanuel.biblegame.entities.User;
import com.emmanuel.biblegame.repositories.ProfileRepository;
import com.emmanuel.biblegame.security.JpaUserDetailsService;
import com.emmanuel.biblegame.security.JwtUtils;
import com.emmanuel.biblegame.services.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JpaUserDetailsService jpaUserDetailsService;
    private final JwtUtils jwtUtils;
    private final ProfileRepository profileRepository;

    public AuthController(UserService userService, AuthenticationManager authenticationManager, JpaUserDetailsService jpaUserDetailsService, JwtUtils jwtUtils, ProfileRepository profileRepository) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jpaUserDetailsService = jpaUserDetailsService;
        this.jwtUtils = jwtUtils;
        this.profileRepository = profileRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto loginRequestDto, HttpServletResponse response){
        try{
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername(), loginRequestDto.getPassword()));
            UserDetails userDetails = jpaUserDetailsService.loadUserByUsername(loginRequestDto.getUsername());
            String token = jwtUtils.generateToken(userDetails);


            Cookie jwtCookie = new Cookie("jwt", token);
            jwtCookie.setMaxAge(60 * 60 * 24);
            jwtCookie.setPath("/");
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false);
            jwtCookie.setMaxAge(24 * 60 * 60);
            response.addCookie(jwtCookie);


            Map<String, String> responseBody = Map.of("message", "login successful", "username", loginRequestDto.getUsername());
            return ResponseEntity.ok().body(responseBody);
        }catch (BadCredentialsException e) {
            Map<String, String> responseBody = Map.of("message", "login failed");
            return ResponseEntity.badRequest().body(responseBody);
        }

    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        User user = userService.saveUser(registerRequest);
        Map<String, Object> response = Map.of("message", user);
        return ResponseEntity.ok().body(response);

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
                // Token válido
                return ResponseEntity.ok(Map.of("message", "Autenticado", "username", username));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Token inválido"));
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Token inválido"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        // Crear cookie con el mismo nombre, valor vacío y expirada
        Cookie jwtCookie = new Cookie("jwt", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false); // o true si usas HTTPS
        jwtCookie.setPath("/api"); // mismo path que la cookie original
        jwtCookie.setMaxAge(0); // expira inmediatamente
        response.addCookie(jwtCookie);

        return ResponseEntity.ok(Map.of("message", "Logout exitoso"));
    }


}
