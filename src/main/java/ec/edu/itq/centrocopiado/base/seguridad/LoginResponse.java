package ec.edu.itq.centrocopiado.base.seguridad;

public record LoginResponse(String token, String usuario, String nombre, String rol) {
}
