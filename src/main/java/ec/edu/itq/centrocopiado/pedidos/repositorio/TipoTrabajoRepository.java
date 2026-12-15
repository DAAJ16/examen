package ec.edu.itq.centrocopiado.pedidos.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import ec.edu.itq.centrocopiado.pedidos.modelo.TipoTrabajo;

@Repository
public class TipoTrabajoRepository {

    private static final RowMapper<TipoTrabajo> FILA = (rs, n) -> new TipoTrabajo(
            rs.getLong("id"), rs.getString("nombre"), rs.getBigDecimal("precio_unitario"));

    private final JdbcClient jdbc;

    public TipoTrabajoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<TipoTrabajo> listar() {
        return jdbc.sql("SELECT id, nombre, precio_unitario FROM tipo_trabajo ORDER BY nombre").query(FILA).list();
    }

    public Optional<TipoTrabajo> buscarPorId(long id) {
        return jdbc.sql("SELECT id, nombre, precio_unitario FROM tipo_trabajo WHERE id = :id")
                .param("id", id).query(FILA).optional();
    }
}
