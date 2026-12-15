package ec.edu.itq.centrocopiado.base.error;

import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import ec.edu.itq.centrocopiado.base.error.ApiError.CampoError;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.DatabindException;

/** Convierte cada excepción en un ApiError con su código HTTP. Así los Controller no tienen try/catch. */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    /** Falló Bean Validation (@Valid): se devuelve un mensaje por campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validacion(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<CampoError> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new CampoError(e.getField(), e.getDefaultMessage()))
                .sorted(Comparator.comparing(CampoError::campo).thenComparing(CampoError::mensaje))
                .toList();
        return responder(HttpStatus.BAD_REQUEST, "Hay campos con errores", request, campos);
    }

    /** JSON mal escrito o con un tipo incorrecto, por ejemplo cantidad = "abc" o estado = "X". */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        if (ex.getCause() instanceof DatabindException causa && !causa.getPath().isEmpty()) {
            String campo = causa.getPath().getLast().getPropertyName();
            if (campo != null) {
                return responder(HttpStatus.BAD_REQUEST, "Hay campos con errores", request,
                        List.of(new CampoError(campo, "El valor enviado no es válido para este campo")));
            }
        }
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido", request, List.of());
    }

    /** Parámetro de la URL con tipo incorrecto, por ejemplo /pedidos/abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> parametroInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "El valor de '" + ex.getName() + "' no es válido", request, List.of());
    }

    @ExceptionHandler(DatoInvalidoException.class)
    ResponseEntity<ApiError> datoInvalido(DatoInvalidoException ex, HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "Hay campos con errores", request,
                List.of(new CampoError(ex.getCampo(), ex.getMessage())));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    ResponseEntity<ApiError> noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest request) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    ResponseEntity<ApiError> reglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), request, List.of());
    }

    /** Última barrera: si PostgreSQL rechaza el dato por UNIQUE, CHECK o FK, es 409 y no 500. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> restriccionBaseDatos(DataIntegrityViolationException ex, HttpServletRequest request) {
        String detalle = String.valueOf(ex.getMostSpecificCause().getMessage());
        log.warn("La base de datos rechazó el dato: {}", detalle);
        String mensaje = detalle.contains("uq_pedido_codigo")
                ? "Ya existe un pedido con ese código"
                : "La base de datos rechazó el dato porque no cumple una restricción";
        return responder(HttpStatus.CONFLICT, mensaje, request, List.of());
    }

    /** Lo demás: errores propios de Spring (405, 415, ruta inexistente...) o un fallo inesperado (500). */
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> otros(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse respuesta) {
            HttpStatus status = HttpStatus.valueOf(respuesta.getStatusCode().value());
            String mensaje = switch (status) {
                case NOT_FOUND -> "La ruta no existe";
                case METHOD_NOT_ALLOWED -> "Método HTTP no permitido en esta ruta";
                case UNSUPPORTED_MEDIA_TYPE -> "El cuerpo debe enviarse como application/json";
                default -> "La petición no es válida";
            };
            return responder(status, mensaje, request, List.of());
        }
        log.error("Error inesperado en {}", request.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado en el servidor", request, List.of());
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String mensaje, HttpServletRequest request,
                                               List<CampoError> campos) {
        return ResponseEntity.status(status).body(ApiError.de(status, mensaje, request.getRequestURI(), campos));
    }
}
