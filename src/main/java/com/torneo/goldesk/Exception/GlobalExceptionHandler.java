package com.torneo.goldesk.Exception;

import com.torneo.goldesk.dto.errorManager.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(GoldeskException.class)
    public ResponseEntity<ErrorResponseDTO> handleGoldeskException(GoldeskException ex,
                                                                   HttpServletRequest request){
        log.error("GoldeskException en {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        ErrorResponseDTO error= new ErrorResponseDTO(
                ex.getStatus().value(),
                ex.getErrorCode(),
                ex.getMessage(),
                request.getRequestURI(),
                System.currentTimeMillis()
        );
        return new ResponseEntity<>(error,ex.getStatus());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericRuntime(RuntimeException ex,
                                                                 HttpServletRequest request){
        log.error("RuntimeException en {}: {}", request.getRequestURI(), ex.getMessage(), ex); // <-- clave
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                "GENERIC_ERROR",
                ex.getMessage(),
                request.getRequestURI(),
                System.currentTimeMillis()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Acceso denegado en {}: {}", request.getRequestURI(), ex.getMessage());
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(),
                "FORBIDDEN_ACCESS",
                "No tienes permisos suficientes para realizar esta acción",
                request.getRequestURI(),
                System.currentTimeMillis()
        );
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }
}