package ec.edu.itq.centrocopiado.base.error;

/** El registro buscado no existe: en REST es 404 y en SOAP es un SOAP Fault. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
