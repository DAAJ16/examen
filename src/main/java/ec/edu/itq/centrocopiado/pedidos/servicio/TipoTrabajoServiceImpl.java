package ec.edu.itq.centrocopiado.pedidos.servicio;

import java.util.List;

import org.springframework.stereotype.Service;

import ec.edu.itq.centrocopiado.pedidos.dto.TipoTrabajoResponse;
import ec.edu.itq.centrocopiado.pedidos.repositorio.TipoTrabajoRepository;

@Service
public class TipoTrabajoServiceImpl implements TipoTrabajoService {

    private final TipoTrabajoRepository tipos;

    public TipoTrabajoServiceImpl(TipoTrabajoRepository tipos) {
        this.tipos = tipos;
    }

    @Override
    public List<TipoTrabajoResponse> listar() {
        return tipos.listar().stream().map(TipoTrabajoResponse::de).toList();
    }
}
