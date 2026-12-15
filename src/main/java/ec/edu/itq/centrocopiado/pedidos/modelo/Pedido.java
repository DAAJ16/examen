package ec.edu.itq.centrocopiado.pedidos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Fila de la tabla pedido junto con su tipo de trabajo. El id es null mientras no se guarda. */
public record Pedido(
        Long id,
        String codigo,
        String clienteNombre,
        int cantidad,
        LocalDate fechaPedido,
        BigDecimal total,
        EstadoPedido estado,
        TipoTrabajo tipoTrabajo) {

    public boolean estaEntregado() {
        return estado == EstadoPedido.ENTREGADO;
    }
}
