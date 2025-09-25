package br.com.senior.desafio.backend.infrastructure.web.handler;

import br.com.senior.desafio.backend.infrastructure.web.dto.response.ApiErrorDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDTO> handleIllegalArgumentException(IllegalArgumentException ex) {
        ApiErrorDTO error = new ApiErrorDTO(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                java.time.LocalDateTime.now()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiErrorDTO> handleIllegalStateException(IllegalStateException ex) {
        ApiErrorDTO error = new ApiErrorDTO(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                java.time.LocalDateTime.now()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}