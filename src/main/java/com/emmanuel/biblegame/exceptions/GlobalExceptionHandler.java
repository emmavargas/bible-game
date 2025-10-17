package com.emmanuel.biblegame.exceptions;

import com.emmanuel.biblegame.dtos.ApiErrorDto;
import com.emmanuel.biblegame.dtos.GameOverDto;
import com.emmanuel.biblegame.entities.GameSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errores = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (msg1, msg2) -> msg1 + ", " + msg2 // si hay más de un error en el mismo campo
                ));

        ApiErrorDto apiErrorDto = new ApiErrorDto();
        apiErrorDto.setTimestamp(LocalDateTime.now());
        apiErrorDto.setStatus(HttpStatus.BAD_REQUEST.value());
        apiErrorDto.setError(HttpStatus.BAD_REQUEST.getReasonPhrase());
        apiErrorDto.setDetails(errores);

        return ResponseEntity.badRequest().body(apiErrorDto);
    }


    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<?> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
        ApiErrorDto apiErrorDto = new ApiErrorDto();
        apiErrorDto.setTimestamp(LocalDateTime.now());
        apiErrorDto.setStatus(409);
        apiErrorDto.setError("Conflict");
        apiErrorDto.setDetails(Map.of("username", ex.getMessage()));
        return ResponseEntity.status(409).body(apiErrorDto);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<?> handleEmailAlreadyExistsException(EmailAlreadyExistsException ex) {
        ApiErrorDto apiErrorDto = new ApiErrorDto();
        apiErrorDto.setTimestamp(LocalDateTime.now());
        apiErrorDto.setStatus(409);
        apiErrorDto.setError("Conflict");
        apiErrorDto.setDetails(Map.of("email", ex.getMessage()));
        return ResponseEntity.status(409).body(apiErrorDto);
    }
    @ExceptionHandler(EmailNotRegisteredException.class)
    public ResponseEntity<?> handleEmailNotRegisteredException(EmailNotRegisteredException ex) {
        ApiErrorDto apiErrorDto = new ApiErrorDto();
        apiErrorDto.setTimestamp(LocalDateTime.now());
        apiErrorDto.setStatus(409);
        apiErrorDto.setError("Dont Exist");
        apiErrorDto.setDetails(Map.of("email", ex.getMessage()));
        return ResponseEntity.status(409).body(apiErrorDto);
    }




    @ExceptionHandler(PasswordMismatchException.class)
    public ResponseEntity<?> handlePasswordMismatch(PasswordMismatchException ex) {
        ApiErrorDto apiErrorDto = new ApiErrorDto();
        apiErrorDto.setStatus(HttpStatus.BAD_REQUEST.value());
        apiErrorDto.setError("Password Mismatch");
        apiErrorDto.setDetails(Map.of("password", ex.getMessage()));
        return ResponseEntity.badRequest().body(apiErrorDto);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAllExceptions(Exception ex) {
        ApiErrorDto apiErrorDto = new ApiErrorDto();
        apiErrorDto.setTimestamp(LocalDateTime.now());
        apiErrorDto.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        apiErrorDto.setError(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        apiErrorDto.setDetails(Map.of("message", ex.getMessage())); // mensaje genérico

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiErrorDto);
    }


}
