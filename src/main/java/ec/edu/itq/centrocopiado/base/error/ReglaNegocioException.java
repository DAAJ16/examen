package ec.edu.itq.centrocopiado.base.error;

/** Los datos tienen buen formato, pero chocan con el estado actual del sistema: 409. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
