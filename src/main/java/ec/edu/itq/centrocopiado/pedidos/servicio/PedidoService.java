package ec.edu.itq.centrocopiado.pedidos.servicio;

import ec.edu.itq.centrocopiado.pedidos.dto.PaginaResponse;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoRequest;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoResponse;
import ec.edu.itq.centrocopiado.pedidos.dto.ResumenResponse;
import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;

/** Operaciones de pedidos. La usan tanto el Controller REST como el Endpoint SOAP. */
public interface PedidoService {

    /** @param estado null para no filtrar por estado */
    PaginaResponse<PedidoResponse> listar(String texto, EstadoPedido estado, int pagina, int tamano);

    PedidoResponse buscarPorId(long id);

    PedidoResponse buscarPorCodigo(String codigo);

    PedidoResponse crear(PedidoRequest datos);

    PedidoResponse editar(long id, PedidoRequest datos);

    void eliminar(long id);

    ResumenResponse resumen();
}
