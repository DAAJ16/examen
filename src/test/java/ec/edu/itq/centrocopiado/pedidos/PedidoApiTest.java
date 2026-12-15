package ec.edu.itq.centrocopiado.pedidos;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItems;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import ec.edu.itq.centrocopiado.base.error.RecursoNoEncontradoException;
import ec.edu.itq.centrocopiado.base.error.ReglaNegocioException;
import ec.edu.itq.centrocopiado.base.seguridad.ErroresSeguridad;
import ec.edu.itq.centrocopiado.base.seguridad.SeguridadConfig;
import ec.edu.itq.centrocopiado.base.seguridad.UsuarioService;
import ec.edu.itq.centrocopiado.pedidos.api.PedidoController;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoResponse;
import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;
import ec.edu.itq.centrocopiado.pedidos.servicio.PedidoService;

/** Prueba los códigos HTTP y la seguridad por rol, con el Service simulado. */
@WebMvcTest(PedidoController.class)
@Import({SeguridadConfig.class, ErroresSeguridad.class})
class PedidoApiTest {

    private static final String RUTA = "/api/v1/pedidos";
    private static final String VALIDO = """
            {"codigo":"IMP-0009","clienteNombre":"Ana","cantidad":10,"fechaPedido":"2026-12-01",
             "estado":"PENDIENTE","tipoTrabajoId":1}""";

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private PedidoService servicio;
    @MockitoBean
    private UsuarioService usuarios;

    @Test
    @DisplayName("401 sin token")
    void sinToken() throws Exception {
        mvc.perform(get(RUTA)).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        verifyNoInteractions(servicio);
    }

    @Test
    @DisplayName("403 si el operador intenta eliminar")
    void operadorNoElimina() throws Exception {
        mvc.perform(delete(RUTA + "/1").with(rol("OPERADOR")))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        verifyNoInteractions(servicio);
    }

    @Test
    @DisplayName("204 si elimina el administrador")
    void adminElimina() throws Exception {
        mvc.perform(delete(RUTA + "/1").with(rol("ADMINISTRADOR"))).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("201 y Location al crear")
    void crear() throws Exception {
        when(servicio.crear(any())).thenReturn(new PedidoResponse(9L, "IMP-0009", "Ana", 10,
                LocalDate.of(2026, 12, 1), new BigDecimal("0.50"), EstadoPedido.PENDIENTE, 1L, "B/N",
                new BigDecimal("0.05")));
        mvc.perform(post(RUTA).with(rol("OPERADOR")).contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/pedidos/9")));
    }

    @Test
    @DisplayName("400 con un mensaje por cada campo inválido")
    void camposInvalidos() throws Exception {
        String malo = """
                {"codigo":"X1","clienteNombre":" ","cantidad":5001,"fechaPedido":"2999-01-01",
                 "estado":null,"tipoTrabajoId":null}""";
        mvc.perform(post(RUTA).with(rol("OPERADOR")).contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo").value(hasItems(
                        "codigo", "clienteNombre", "cantidad", "fechaPedido", "estado", "tipoTrabajoId")));
        verifyNoInteractions(servicio);
    }

    @Test
    @DisplayName("400 si el estado no es uno de los tres permitidos")
    void estadoInvalido() throws Exception {
        mvc.perform(post(RUTA).with(rol("OPERADOR")).contentType(MediaType.APPLICATION_JSON)
                        .content(VALIDO.replace("PENDIENTE", "PERDIDO")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos[0].campo").value("estado"));
    }

    @Test
    @DisplayName("404 si el pedido no existe")
    void noExiste() throws Exception {
        when(servicio.buscarPorId(99L)).thenThrow(new RecursoNoEncontradoException("No existe"));
        mvc.perform(get(RUTA + "/99").with(rol("OPERADOR"))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("409 por la regla de negocio, al editar y al eliminar")
    void reglaNegocio() throws Exception {
        when(servicio.editar(eq(1L), any())).thenThrow(new ReglaNegocioException("ya fue ENTREGADO"));
        doThrow(new ReglaNegocioException("ya fue ENTREGADO")).when(servicio).eliminar(anyLong());
        mvc.perform(put(RUTA + "/1").with(rol("OPERADOR")).contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.mensaje").value("ya fue ENTREGADO"));
        mvc.perform(delete(RUTA + "/1").with(rol("ADMINISTRADOR"))).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("409, y no 500, si la restricción UNIQUE de la base rechaza el dato")
    void restriccionBaseDatos() throws Exception {
        when(servicio.crear(any())).thenThrow(new DataIntegrityViolationException("x",
                new RuntimeException("viola la restricción uq_pedido_codigo")));
        mvc.perform(post(RUTA).with(rol("OPERADOR")).contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un pedido con ese código"));
    }

    private static RequestPostProcessor rol(String rol) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }
}
