package pe.hnhu.hce.controller;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import pe.hnhu.hce.dto.ErrorApi;
import pe.hnhu.hce.service.Problema;

@RestControllerAdvice
public class Errores {
    private static final Logger LOG = LoggerFactory.getLogger(Errores.class);

    @ExceptionHandler(Problema.class)
    ResponseEntity<ErrorApi> problema(Problema problema) {
        return respuesta(problema.estado().value(), problema.getMessage());
    }

    @ExceptionHandler(AuthenticationServiceException.class)
    ResponseEntity<ErrorApi> autenticacionNoDisponible(AuthenticationServiceException error) {
        return interno(error);
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorApi> credenciales() {
        return respuesta(401, "El usuario o la contraseña no son válidos.");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ErrorApi> tamano() {
        return respuesta(413, "El archivo supera el límite de 10 MB.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ErrorApi> tipo() {
        return respuesta(415, "El formato de la solicitud no está admitido.");
    }

    @ExceptionHandler({TypeMismatchException.class, HttpMessageNotReadableException.class,
            ConstraintViolationException.class, MultipartException.class})
    ResponseEntity<ErrorApi> solicitud() {
        return respuesta(400, "Revisa los datos de la solicitud.");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorApi> interno(Exception error) {
        if (error instanceof ErrorResponse web && web.getStatusCode().is4xxClientError()) {
            int code = web.getStatusCode().value();
            return respuesta(code, code == 404 ? "No se encontró el recurso solicitado."
                    : "Revisa los datos de la solicitud.");
        }
        LOG.error("Error al procesar la solicitud ({})", error.getClass().getSimpleName());
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Ocurrió un error. Intenta de nuevo.");
    }

    private ResponseEntity<ErrorApi> respuesta(int estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorApi(estado, mensaje));
    }
}
