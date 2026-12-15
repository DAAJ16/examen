package ec.edu.itq.centrocopiado.pedidos.dto;

import java.math.BigDecimal;

/** Cuántos pedidos hay en cada estado y cuánto dinero falta por entregar. */
public record ResumenResponse(long pendientes, long listos, long entregados, BigDecimal porEntregar) {
}
