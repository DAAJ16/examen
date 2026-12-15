package ec.edu.itq.centrocopiado.base.seguridad;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Busca el usuario en PostgreSQL. Spring Security compara la clave con BCrypt. */
@Service
public class UsuarioService implements UserDetailsService {

    private final JdbcClient jdbc;

    public UsuarioService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UsuarioSesion loadUserByUsername(String usuario) {
        return jdbc.sql("SELECT usuario, nombre, clave_hash, rol FROM usuario WHERE usuario = :usuario")
                .param("usuario", usuario)
                .query((rs, fila) -> new UsuarioSesion(
                        rs.getString("usuario"),
                        rs.getString("nombre"),
                        rs.getString("clave_hash"),
                        rs.getString("rol")))
                .optional()
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}
