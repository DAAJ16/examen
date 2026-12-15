package ec.edu.itq.centrocopiado.pedidos.modelo;

import java.math.BigDecimal;

/** Fila de la tabla tipo_trabajo. */
public record TipoTrabajo(Long id, String nombre, BigDecimal precioUnitario) {
}
