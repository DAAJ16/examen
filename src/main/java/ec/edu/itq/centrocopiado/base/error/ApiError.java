package ec.edu.itq.centrocopiado.base.error;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;

/** Formato único de todos los errores que devuelve la API. */
public record ApiError(
        Instant fecha,
        int status,
        String error,
        String mensaje,
        String ruta,
        List<CampoError> campos) {

    /** Error de un campo concreto, para mostrarlo debajo de su input en el front. */
    public record CampoError(String campo, String mensaje) {
    }

    public static ApiError de(HttpStatus status, String mensaje, String ruta) {
        return de(status, mensaje, ruta, List.of());
    }

    public static ApiError de(HttpStatus status, String mensaje, String ruta, List<CampoError> campos) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), mensaje, ruta, campos);
    }
}
