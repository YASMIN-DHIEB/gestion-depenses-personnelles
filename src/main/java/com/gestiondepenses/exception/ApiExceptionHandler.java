package com.gestiondepenses.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, Object>> introuvable(RessourceIntrouvableException e) { return body(HttpStatus.NOT_FOUND, e.getMessage()); }
    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<Map<String, Object>> conflit(ConflitException e) { return body(HttpStatus.CONFLICT, e.getMessage()); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integrite(DataIntegrityViolationException e) { return body(HttpStatus.CONFLICT, "La ressource entre en conflit avec une donnée existante."); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage()).distinct().collect(Collectors.joining("; "));
        return body(HttpStatus.BAD_REQUEST, message);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> requeteIllisible(HttpMessageNotReadableException e) { return body(HttpStatus.BAD_REQUEST, "Corps de requête invalide ou date au format incorrect (attendu : AAAA-MM-JJ)."); }
    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("timestamp", LocalDateTime.now()); result.put("status", status.value()); result.put("error", status.getReasonPhrase()); result.put("message", message);
        return ResponseEntity.status(status).body(result);
    }
}
