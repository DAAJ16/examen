package ec.edu.itq.centrocopiado.base.seguridad;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.itq.centrocopiado.base.error.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/** Login: cambia usuario y clave por un token JWT. Es la única ruta REST pública. */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager autenticador;
    private final TokenService tokens;

    public AuthController(AuthenticationManager autenticador, TokenService tokens) {
        this.autenticador = autenticador;
        this.tokens = tokens;
    }

    @PostMapping("/login")
    LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        var resultado = autenticador.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(datos.usuario(), datos.clave()));
        var usuario = (UsuarioSesion) resultado.getPrincipal();
        return new LoginResponse(tokens.crear(usuario), usuario.usuario(), usuario.nombre(), usuario.rol());
    }

    /** El mensaje no dice si falló el usuario o la clave, para no dar pistas. */
    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ApiError> credencialesMalas(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiError.de(HttpStatus.UNAUTHORIZED, "Usuario o clave incorrectos", request.getRequestURI()));
    }
}
