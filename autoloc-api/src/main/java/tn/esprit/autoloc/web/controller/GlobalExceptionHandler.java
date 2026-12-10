package tn.esprit.autoloc.web.controller;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErreurApi(int statut, String message, Instant horodatage, Map<String, String> champs) {
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurApi> introuvable(ResourceNotFoundException exception) {
        return reponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurApi> requeteInvalide(IllegalArgumentException exception) {
        return reponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> validation(MethodArgumentNotValidException exception) {
        Map<String, String> champs = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(erreur -> champs.put(erreur.getField(), erreur.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides", champs);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErreurApi> validationDeListe(ConstraintViolationException exception) {
        Map<String, String> champs = new LinkedHashMap<>();
        exception.getConstraintViolations()
                .forEach(erreur -> champs.put(erreur.getPropertyPath().toString(), erreur.getMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides", champs);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErreurApi> requeteIllisible(Exception exception) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête mal formée ou paramètre manquant");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurApi> conflit(DataIntegrityViolationException exception) {
        return reponse(HttpStatus.CONFLICT, "Opération refusée : elle viole une contrainte de la base de données");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurApi> inattendue(Exception exception) {
        // Les erreurs de Spring MVC (404 de route, 405, 415...) gardent leur code d'origine
        if (exception instanceof ErrorResponse erreur) {
            return reponse(erreur.getStatusCode(), erreur.getBody().getDetail());
        }
        log.error("Erreur non gérée", exception);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur");
    }

    private ResponseEntity<ErreurApi> reponse(HttpStatusCode statut, String message) {
        return reponse(statut, message, Map.of());
    }

    private ResponseEntity<ErreurApi> reponse(HttpStatusCode statut, String message, Map<String, String> champs) {
        return ResponseEntity.status(statut)
                .body(new ErreurApi(statut.value(), message, Instant.now(), champs));
    }
}
