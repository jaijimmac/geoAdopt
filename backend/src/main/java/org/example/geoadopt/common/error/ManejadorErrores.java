package org.example.geoadopt.common.error;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ManejadorErrores {
    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorRespuesta> api(ApiException e) {
        return responder(e.getStatus(), new ErrorRespuesta(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> validacion(MethodArgumentNotValidException e) {
        List<String> detalles = e.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
                .sorted()
                .toList();
        String mensaje = "Datos no válidos: " + String.join(", ", detalles);
        return responder(HttpStatus.BAD_REQUEST, new ErrorRespuesta(mensaje, detalles));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> jsonIncorrecto(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST,
                new ErrorRespuesta("El cuerpo de la petición no es un JSON válido o algún dato tiene un tipo incorrecto"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorRespuesta> parametroIncorrecto(MethodArgumentTypeMismatchException e) {
        boolean esBooleano = e.getRequiredType() == Boolean.class;
        return responder(HttpStatus.BAD_REQUEST,
                new ErrorRespuesta("El parámetro '" + e.getName() + "' debe ser "
                        + (esBooleano ? "true o false" : "un número")));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorRespuesta> sinPermiso(AccessDeniedException e) {
        return responder(HttpStatus.FORBIDDEN, new ErrorRespuesta("No tienes permiso"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorRespuesta> rutaNoExiste(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, new ErrorRespuesta("La ruta no existe"));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED,
                new ErrorRespuesta("Método " + e.getMethod() + " no permitido en esta ruta"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> tipoNoSoportado(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                new ErrorRespuesta("El cuerpo debe enviarse como JSON (Content-Type: application/json)"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorRespuesta> conEstado(ResponseStatusException e) {
        HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());
        String mensaje = e.getReason() != null ? e.getReason() : status.getReasonPhrase();
        return responder(status, new ErrorRespuesta(mensaje));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorRespuesta> integridad(DataIntegrityViolationException e) {
        log.warn("Restricción de la base de datos incumplida: {}", e.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT,
                new ErrorRespuesta("Los datos no son compatibles con los que ya existen"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuesta> inesperado(Exception e) {
        log.error("Error inesperado en la API", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, new ErrorRespuesta("Error interno del servidor"));
    }

    private static ResponseEntity<ErrorRespuesta> responder(HttpStatus status, ErrorRespuesta cuerpo) {
        return ResponseEntity.status(status).body(cuerpo);
    }
}
