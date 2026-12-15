package ec.edu.itq.centrocopiado.pedidos.dto;

import java.util.List;

/** Una página del listado. La primera página es la 0. */
public record PaginaResponse<T>(List<T> contenido, int pagina, int tamano, long totalElementos, int totalPaginas) {

    public static <T> PaginaResponse<T> de(List<T> contenido, int pagina, int tamano, long totalElementos) {
        int totalPaginas = (int) Math.ceilDiv(totalElementos, (long) tamano);
        return new PaginaResponse<>(contenido, pagina, tamano, totalElementos, totalPaginas);
    }
}
