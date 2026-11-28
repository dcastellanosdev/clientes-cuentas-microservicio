package com.clientescuentas.infrastructure.adapter.in.rest.exception;

import com.clientescuentas.domain.exception.ClienteNoEncontradoException;
import com.clientescuentas.domain.exception.CuentaNoEncontradaException;
import com.clientescuentas.domain.exception.DominioException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DominioException.class)
    public ProblemDetail manejarExcepcionDominio(DominioException ex, HttpServletRequest request) {
        return switch (ex) {
            case ClienteNoEncontradoException e -> construirProblemDetail(
                    HttpStatus.NOT_FOUND, "Cliente no encontrado", e.getMessage(), request);
            case CuentaNoEncontradaException e -> construirProblemDetail(
                    HttpStatus.NOT_FOUND, "Cuenta bancaria no encontrada", e.getMessage(), request);
        };
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacionCuerpo(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errores = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "Valor inválido",
                        (primero, segundo) -> primero,
                        LinkedHashMap::new
                ));

        ProblemDetail problem = construirProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Error de validación",
                "Los datos enviados en la petición no cumplen las restricciones del contrato",
                request
        );
        problem.setProperty("errors", errores);
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail manejarViolacionRestricciones(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> errores = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        v -> extraerNombreParametro(v.getPropertyPath().toString()),
                        ConstraintViolation::getMessage,
                        (primero, segundo) -> primero,
                        LinkedHashMap::new
                ));

        ProblemDetail problem = construirProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Parámetros inválidos",
                "Alguno de los parámetros de la petición no es válido",
                request
        );
        problem.setProperty("errors", errores);
        return problem;
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail manejarValidacionParametros(HandlerMethodValidationException ex, HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(resultado -> {
            String parametro = resultado.getMethodParameter().getParameterName();
            String clave = parametro != null ? parametro : "parametro";
            String mensaje = resultado.getResolvableErrors().stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .filter(msg -> msg != null && !msg.isBlank())
                    .collect(Collectors.joining("; "));
            errores.put(clave, mensaje.isEmpty() ? "Valor inválido" : mensaje);
        });

        ProblemDetail problem = construirProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Parámetros inválidos",
                "Alguno de los parámetros de la petición no es válido",
                request
        );
        problem.setProperty("errors", errores);
        return problem;
    }

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class,
            IllegalArgumentException.class
    })
    public ProblemDetail manejarPeticionInvalida(Exception ex, HttpServletRequest request) {
        String detalle = switch (ex) {
            case MethodArgumentTypeMismatchException e ->
                    "El parámetro '%s' tiene un formato inválido".formatted(e.getName());
            case HttpMessageNotReadableException ignored ->
                    "El cuerpo JSON de la petición es inválido o contiene valores no permitidos";
            default -> ex.getMessage();
        };

        return construirProblemDetail(HttpStatus.BAD_REQUEST, "Petición inválida", detalle, request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarErrorInesperado(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado procesando {} {}", request.getMethod(), request.getRequestURI(), ex);
        return construirProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                "Ha ocurrido un error inesperado al procesar la solicitud",
                request
        );
    }

    private ProblemDetail construirProblemDetail(
            HttpStatus status,
            String titulo,
            String detalle,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalle);
        problem.setTitle(titulo);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    private String extraerNombreParametro(String ruta) {
        int ultimoPunto = ruta.lastIndexOf('.');
        return ultimoPunto >= 0 ? ruta.substring(ultimoPunto + 1) : ruta;
    }
}
