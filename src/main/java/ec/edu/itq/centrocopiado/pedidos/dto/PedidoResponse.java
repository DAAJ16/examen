package ec.edu.itq.centrocopiado.pedidos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;
import ec.edu.itq.centrocopiado.pedidos.modelo.Pedido;

/** DTO de salida: incluye el nombre y el precio del tipo de trabajo (RF2). */
public record PedidoResponse(
        Long id,
        String codigo,
        String clienteNombre,
        int cantidad,
        LocalDate fechaPedido,
        BigDecimal total,
        EstadoPedido estado,
        Long tipoTrabajoId,
        String tipoTrabajoNombre,
        BigDecimal precioUnitario) {

    public static PedidoResponse de(Pedido p) {
        return new PedidoResponse(p.id(), p.codigo(), p.clienteNombre(), p.cantidad(), p.fechaPedido(), p.total(),
                p.estado(), p.tipoTrabajo().id(), p.tipoTrabajo().nombre(), p.tipoTrabajo().precioUnitario());
    }
}
