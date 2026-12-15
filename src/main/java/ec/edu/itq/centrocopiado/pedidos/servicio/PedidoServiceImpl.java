package ec.edu.itq.centrocopiado.pedidos.servicio;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.itq.centrocopiado.base.error.DatoInvalidoException;
import ec.edu.itq.centrocopiado.base.error.RecursoNoEncontradoException;
import ec.edu.itq.centrocopiado.base.error.ReglaNegocioException;
import ec.edu.itq.centrocopiado.pedidos.dto.PaginaResponse;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoRequest;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoResponse;
import ec.edu.itq.centrocopiado.pedidos.dto.ResumenResponse;
import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;
import ec.edu.itq.centrocopiado.pedidos.modelo.Pedido;
import ec.edu.itq.centrocopiado.pedidos.modelo.TipoTrabajo;
import ec.edu.itq.centrocopiado.pedidos.repositorio.PedidoRepository;
import ec.edu.itq.centrocopiado.pedidos.repositorio.TipoTrabajoRepository;

/** Aquí viven las reglas del negocio. No sabe nada de HTTP ni de SOAP. */
@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidos;
    private final TipoTrabajoRepository tipos;

    public PedidoServiceImpl(PedidoRepository pedidos, TipoTrabajoRepository tipos) {
        this.pedidos = pedidos;
        this.tipos = tipos;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaResponse<PedidoResponse> listar(String texto, EstadoPedido estado, int pagina, int tamano) {
        int paginaValida = Math.max(pagina, 0);
        int tamanoValido = Math.clamp(tamano, 1, 100);
        String filtroTexto = texto == null ? "" : texto.strip();
        String filtroEstado = estado == null ? "" : estado.name();

        long total = pedidos.contar(filtroTexto, filtroEstado);
        List<PedidoResponse> contenido = pedidos
                .listar(filtroTexto, filtroEstado, tamanoValido, (long) paginaValida * tamanoValido)
                .stream().map(PedidoResponse::de).toList();
        return PaginaResponse.de(contenido, paginaValida, tamanoValido, total);
    }

    @Override
    public PedidoResponse buscarPorId(long id) {
        return pedidos.buscarPorId(id).map(PedidoResponse::de).orElseThrow(() -> noExiste(id));
    }

    @Override
    public PedidoResponse buscarPorCodigo(String codigo) {
        return pedidos.buscarPorCodigo(codigo).map(PedidoResponse::de)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un pedido con el código " + codigo));
    }

    @Override
    @Transactional
    public PedidoResponse crear(PedidoRequest datos) {
        validarCodigoLibre(datos.codigo(), null);
        long id = pedidos.insertar(armar(null, datos));
        return buscarPorId(id);
    }

    @Override
    @Transactional
    public PedidoResponse editar(long id, PedidoRequest datos) {
        validarNoEntregado(id, "editar");
        validarCodigoLibre(datos.codigo(), id);
        pedidos.actualizar(armar(id, datos));
        return buscarPorId(id);
    }

    @Override
    @Transactional
    public void eliminar(long id) {
        validarNoEntregado(id, "eliminar");
        pedidos.eliminar(id);
    }

    @Override
    public ResumenResponse resumen() {
        return pedidos.resumen();
    }

    /** REGLA DE NEGOCIO DEL TEMA 4: un pedido ENTREGADO no se puede editar ni eliminar (409). */
    private void validarNoEntregado(long id, String accion) {
        Pedido actual = pedidos.buscarPorIdBloqueando(id).orElseThrow(() -> noExiste(id));
        if (actual.estaEntregado()) {
            throw new ReglaNegocioException(
                    "El pedido " + actual.codigo() + " ya fue ENTREGADO y no se puede " + accion);
        }
    }

    /** El código es único. Al editar se permite que el pedido conserve su propio código. */
    private void validarCodigoLibre(String codigo, Long idPropio) {
        pedidos.buscarPorCodigo(codigo)
                .filter(otro -> !otro.id().equals(idPropio))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un pedido con el código " + codigo);
                });
    }

    /** Une los datos recibidos con el tipo de trabajo y calcula el total = cantidad x precio unitario. */
    private Pedido armar(Long id, PedidoRequest datos) {
        TipoTrabajo tipo = tipos.buscarPorId(datos.tipoTrabajoId())
                .orElseThrow(() -> new DatoInvalidoException("tipoTrabajoId", "El tipo de trabajo elegido no existe"));
        BigDecimal total = tipo.precioUnitario().multiply(BigDecimal.valueOf(datos.cantidad()));
        return new Pedido(id, datos.codigo(), datos.clienteNombre().strip(), datos.cantidad(), datos.fechaPedido(),
                total, datos.estado(), tipo);
    }

    private RecursoNoEncontradoException noExiste(long id) {
        return new RecursoNoEncontradoException("No existe un pedido con el id " + id);
    }
}
