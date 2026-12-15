package ec.edu.itq.centrocopiado.base.error;

/** Un campo tiene un valor que no se acepta (por ejemplo, un tipo de trabajo que no existe): 400. */
public class DatoInvalidoException extends RuntimeException {

    private final String campo;

    public DatoInvalidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
