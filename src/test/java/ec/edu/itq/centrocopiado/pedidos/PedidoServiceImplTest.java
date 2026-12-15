package ec.edu.itq.centrocopiado.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ec.edu.itq.centrocopiado.base.error.DatoInvalidoException;
import ec.edu.itq.centrocopiado.base.error.RecursoNoEncontradoException;
import ec.edu.itq.centrocopiado.base.error.ReglaNegocioException;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoRequest;
import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;
import ec.edu.itq.centrocopiado.pedidos.modelo.Pedido;
import ec.edu.itq.centrocopiado.pedidos.modelo.TipoTrabajo;
import ec.edu.itq.centrocopiado.pedidos.repositorio.PedidoRepository;
import ec.edu.itq.centrocopiado.pedidos.repositorio.TipoTrabajoRepository;
import ec.edu.itq.centrocopiado.pedidos.servicio.PedidoServiceImpl;

/** Prueba las reglas del Service sin base de datos: los repositorios son simulados. */
class PedidoServiceImplTest {

    private static final TipoTrabajo COLOR = new TipoTrabajo(2L, "Impresión a color A4", new BigDecimal("0.25"));

    private PedidoRepository pedidos;
    private TipoTrabajoRepository tipos;
    private PedidoServiceImpl servicio;

    @BeforeEach
    void preparar() {
        pedidos = mock(PedidoRepository.class);
        tipos = mock(TipoTrabajoRepository.class);
        servicio = new PedidoServiceImpl(pedidos, tipos);
        when(tipos.buscarPorId(2L)).thenReturn(Optional.of(COLOR));
    }

    @Test
    @DisplayName("No se edita un pedido ENTREGADO")
    void noEditaEntregado() {
        when(pedidos.buscarPorIdBloqueando(1L)).thenReturn(Optional.of(pedido(1L, EstadoPedido.ENTREGADO)));

        assertThatThrownBy(() -> servicio.editar(1L, datos("IMP-0001", 2L)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ENTREGADO");
        verify(pedidos, never()).actualizar(any());
    }

    @Test
    @DisplayName("No se elimina un pedido ENTREGADO")
    void noEliminaEntregado() {
        when(pedidos.buscarPorIdBloqueando(1L)).thenReturn(Optional.of(pedido(1L, EstadoPedido.ENTREGADO)));

        assertThatThrownBy(() -> servicio.eliminar(1L)).isInstanceOf(ReglaNegocioException.class);
        verify(pedidos, never()).eliminar(anyLong());
    }

    @Test
    @DisplayName("Sí se elimina un pedido LISTO")
    void eliminaListo() {
        when(pedidos.buscarPorIdBloqueando(1L)).thenReturn(Optional.of(pedido(1L, EstadoPedido.LISTO)));

        servicio.eliminar(1L);

        verify(pedidos).eliminar(1L);
    }

    @Test
    @DisplayName("El total es cantidad x precio unitario")
    void calculaTotal() {
        when(pedidos.insertar(any())).thenReturn(9L);
        when(pedidos.buscarPorId(9L)).thenReturn(Optional.of(pedido(9L, EstadoPedido.PENDIENTE)));

        servicio.crear(datos("IMP-0009", 2L));

        var guardado = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidos).insertar(guardado.capture());
        assertThat(guardado.getValue().total()).isEqualByComparingTo("25.00");
    }

    @Test
    @DisplayName("No se repite el código de otro pedido")
    void codigoRepetido() {
        when(pedidos.buscarPorCodigo("IMP-0001")).thenReturn(Optional.of(pedido(1L, EstadoPedido.LISTO)));

        assertThatThrownBy(() -> servicio.crear(datos("IMP-0001", 2L))).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("Al editar, el pedido puede conservar su propio código")
    void conservaSuCodigo() {
        Pedido actual = pedido(1L, EstadoPedido.PENDIENTE);
        when(pedidos.buscarPorIdBloqueando(1L)).thenReturn(Optional.of(actual));
        when(pedidos.buscarPorCodigo("IMP-0001")).thenReturn(Optional.of(actual));
        when(pedidos.buscarPorId(1L)).thenReturn(Optional.of(actual));

        servicio.editar(1L, datos("IMP-0001", 2L));

        verify(pedidos).actualizar(any());
    }

    @Test
    @DisplayName("Un tipo de trabajo inexistente es un dato inválido")
    void tipoInexistente() {
        assertThatThrownBy(() -> servicio.crear(datos("IMP-0009", 99L))).isInstanceOf(DatoInvalidoException.class);
    }

    @Test
    @DisplayName("Un código que no existe lanza la excepción de no encontrado")
    void codigoInexistente() {
        assertThatThrownBy(() -> servicio.buscarPorCodigo("IMP-9999"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    private static PedidoRequest datos(String codigo, long tipoId) {
        return new PedidoRequest(codigo, "Cliente de prueba", 100, LocalDate.of(2026, 12, 1),
                EstadoPedido.PENDIENTE, tipoId);
    }

    private static Pedido pedido(Long id, EstadoPedido estado) {
        return new Pedido(id, "IMP-0001", "Cliente de prueba", 100, LocalDate.of(2026, 12, 1),
                new BigDecimal("25.00"), estado, COLOR);
    }
}
