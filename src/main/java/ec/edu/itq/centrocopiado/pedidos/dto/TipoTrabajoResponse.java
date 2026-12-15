package ec.edu.itq.centrocopiado.pedidos.dto;

import java.math.BigDecimal;

import ec.edu.itq.centrocopiado.pedidos.modelo.TipoTrabajo;

public record TipoTrabajoResponse(Long id, String nombre, BigDecimal precioUnitario) {

    public static TipoTrabajoResponse de(TipoTrabajo t) {
        return new TipoTrabajoResponse(t.id(), t.nombre(), t.precioUnitario());
    }
}
