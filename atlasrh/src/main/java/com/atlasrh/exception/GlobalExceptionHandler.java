package com.atlasrh.exception;

import com.atlasrh.dto.ErrorResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponseDto> gererIntrouvable(
            NotFoundException exception) {
        return reponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponseDto> gererRequeteInvalide(
            BadRequestException exception) {
        return reponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponseDto> gererAccesInterdit(
            ForbiddenException exception) {
        return reponse(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponseDto> gererConflit(
            ConflictException exception) {
        return reponse(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> gererArgumentInvalide(
            IllegalArgumentException exception) {
        return reponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> gererEtatInvalide(
            IllegalStateException exception) {
        return reponse(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> gererValidation(
            MethodArgumentNotValidException exception) {

        Map<String, String> erreurs = new HashMap<>();
        for (FieldError erreur : exception.getBindingResult().getFieldErrors()) {
            erreurs.put(erreur.getField(), erreur.getDefaultMessage());
        }

        ErrorResponseDto corps = new ErrorResponseDto();
        corps.setStatus(HttpStatus.BAD_REQUEST.value());
        corps.setMessage("La requête contient des données invalides.");
        corps.setErreurs(erreurs);

        return ResponseEntity.badRequest().body(corps);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> gererCorpsInvalide(
            HttpMessageNotReadableException exception) {
        return reponse(HttpStatus.BAD_REQUEST,
                "Le corps de la requête est invalide.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> gererErreurInattendue(
            Exception exception) {
        log.error("Erreur inattendue : ", exception);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne s'est produite.");
    }

    private ResponseEntity<ErrorResponseDto> reponse(
            HttpStatus statut, String message) {

        ErrorResponseDto corps = new ErrorResponseDto();
        corps.setStatus(statut.value());
        corps.setMessage(message);

        return ResponseEntity.status(statut).body(corps);
    }
}
