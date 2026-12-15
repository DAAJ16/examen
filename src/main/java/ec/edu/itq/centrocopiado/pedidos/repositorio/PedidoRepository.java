package ec.edu.itq.centrocopiado.pedidos.repositorio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import ec.edu.itq.centrocopiado.pedidos.dto.ResumenResponse;
import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;
import ec.edu.itq.centrocopiado.pedidos.modelo.Pedido;
import ec.edu.itq.centrocopiado.pedidos.modelo.TipoTrabajo;

/**
 * Único lugar con SQL de pedidos. JdbcClient usa PreparedStatement por dentro:
 * los valores viajan como parámetros (:codigo), así que no hay inyección SQL.
 */
@Repository
public class PedidoRepository {

    private static final String SELECT_PEDIDO = """
            SELECT p.id, p.codigo, p.cliente_nombre, p.cantidad, p.fecha_pedido, p.total, p.estado,
                   t.id AS tipo_id, t.nombre AS tipo_nombre, t.precio_unitario
            FROM pedido p
            JOIN tipo_trabajo t ON t.id = p.tipo_trabajo_id
            """;

    /** Filtros opcionales: un texto vacío significa "sin filtro". */
    private static final String FILTRO = """
            WHERE (:estado = '' OR p.estado = :estado)
              AND (:texto = '' OR strpos(lower(p.codigo), lower(:texto)) > 0
                               OR strpos(lower(p.cliente_nombre), lower(:texto)) > 0)
            """;

    private static final RowMapper<Pedido> FILA = (rs, n) -> new Pedido(
            rs.getLong("id"),
            rs.getString("codigo"),
            rs.getString("cliente_nombre"),
            rs.getInt("cantidad"),
            rs.getObject("fecha_pedido", LocalDate.class),
            rs.getBigDecimal("total"),
            EstadoPedido.valueOf(rs.getString("estado")),
            new TipoTrabajo(rs.getLong("tipo_id"), rs.getString("tipo_nombre"), rs.getBigDecimal("precio_unitario")));

    private final JdbcClient jdbc;

    public PedidoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Pedido> listar(String texto, String estado, int tamano, long desde) {
        return jdbc.sql(SELECT_PEDIDO + FILTRO + " ORDER BY p.codigo DESC LIMIT :tamano OFFSET :desde")
                .param("texto", texto).param("estado", estado)
                .param("tamano", tamano).param("desde", desde)
                .query(FILA).list();
    }

    public long contar(String texto, String estado) {
        return jdbc.sql("SELECT count(*) FROM pedido p " + FILTRO)
                .param("texto", texto).param("estado", estado)
                .query(Long.class).single();
    }

    public Optional<Pedido> buscarPorId(long id) {
        return jdbc.sql(SELECT_PEDIDO + "WHERE p.id = :id").param("id", id).query(FILA).optional();
    }

    /**
     * Igual que buscarPorId, pero bloquea la fila hasta que termine la transacción (FOR UPDATE).
     * Así nadie puede marcar el pedido como ENTREGADO entre la revisión de la regla y el cambio.
     */
    public Optional<Pedido> buscarPorIdBloqueando(long id) {
        return jdbc.sql(SELECT_PEDIDO + "WHERE p.id = :id FOR UPDATE OF p").param("id", id).query(FILA).optional();
    }

    public Optional<Pedido> buscarPorCodigo(String codigo) {
        return jdbc.sql(SELECT_PEDIDO + "WHERE p.codigo = :codigo").param("codigo", codigo).query(FILA).optional();
    }

    public long insertar(Pedido p) {
        return jdbc.sql("""
                INSERT INTO pedido (codigo, cliente_nombre, cantidad, fecha_pedido, total, estado, tipo_trabajo_id)
                VALUES (:codigo, :cliente, :cantidad, :fecha, :total, :estado, :tipo)
                RETURNING id
                """)
                .param("codigo", p.codigo()).param("cliente", p.clienteNombre())
                .param("cantidad", p.cantidad()).param("fecha", p.fechaPedido())
                .param("total", p.total()).param("estado", p.estado().name())
                .param("tipo", p.tipoTrabajo().id())
                .query(Long.class).single();
    }

    public void actualizar(Pedido p) {
        jdbc.sql("""
                UPDATE pedido
                SET codigo = :codigo, cliente_nombre = :cliente, cantidad = :cantidad, fecha_pedido = :fecha,
                    total = :total, estado = :estado, tipo_trabajo_id = :tipo
                WHERE id = :id
                """)
                .param("codigo", p.codigo()).param("cliente", p.clienteNombre())
                .param("cantidad", p.cantidad()).param("fecha", p.fechaPedido())
                .param("total", p.total()).param("estado", p.estado().name())
                .param("tipo", p.tipoTrabajo().id()).param("id", p.id())
                .update();
    }

    public void eliminar(long id) {
        jdbc.sql("DELETE FROM pedido WHERE id = :id").param("id", id).update();
    }

    public ResumenResponse resumen() {
        return jdbc.sql("""
                SELECT count(*) FILTER (WHERE estado = 'PENDIENTE') AS pendientes,
                       count(*) FILTER (WHERE estado = 'LISTO')     AS listos,
                       count(*) FILTER (WHERE estado = 'ENTREGADO') AS entregados,
                       coalesce(sum(total) FILTER (WHERE estado <> 'ENTREGADO'), 0) AS por_entregar
                FROM pedido
                """)
                .query((rs, n) -> new ResumenResponse(rs.getLong("pendientes"), rs.getLong("listos"),
                        rs.getLong("entregados"), rs.getBigDecimal("por_entregar")))
                .single();
    }
}
