package com.bcsystems.siga.exception;

import org.springframework.data.mongodb.UncategorizedMongoDbException;
import org.springframework.dao.OptimisticLockingFailureException;
import com.mongodb.MongoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InvalidEntryException.class)
    public ResponseEntity<Map<String, String>> handleInvalidEntry(InvalidEntryException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrity(DataIntegrityViolationException ex) {
        String message = "Ya existe un registro con ese valor único";
        if (ex.getMessage() != null && (ex.getMessage().contains("Duplicate entry") || ex.getMessage().contains("E11000"))) {
            message = "El valor ya existe en la base de datos";
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", message));
    }

    /** Dos peticiones modificaron a la vez el mismo documento (@Version) o Mongo abortó la transacción por conflicto. */
    @ExceptionHandler({OptimisticLockingFailureException.class, UncategorizedMongoDbException.class})
    public ResponseEntity<Map<String, String>> handleConcurrency(Exception ex) {
        boolean transitorio = ex instanceof OptimisticLockingFailureException
                || (ex.getCause() instanceof MongoException me && me.hasErrorLabel("TransientTransactionError"));
        if (!transitorio) {
            return handleGeneral(ex);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El registro fue modificado por otra operación al mismo tiempo. Intenta de nuevo."));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Error de validación");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Error interno del servidor: " + ex.getMessage()));
    }
}
