package ec.edu.itq.centrocopiado.base.seguridad;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuario de la tabla "usuario" en la forma que entiende Spring Security. */
public record UsuarioSesion(String usuario, String nombre, String claveHash, String rol) implements UserDetails {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() {
        return claveHash;
    }

    @Override
    public String getUsername() {
        return usuario;
    }

    /** Evita que el hash aparezca si alguien imprime el objeto en un log. */
    @Override
    public String toString() {
        return "UsuarioSesion[" + usuario + ", " + rol + "]";
    }
}
