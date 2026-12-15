package ec.edu.itq.centrocopiado.pedidos.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.itq.centrocopiado.pedidos.dto.TipoTrabajoResponse;
import ec.edu.itq.centrocopiado.pedidos.servicio.TipoTrabajoService;

/** Lista los tipos de trabajo para llenar el select del formulario (RF6). */
@RestController
@RequestMapping("/api/v1/tipos-trabajo")
public class TipoTrabajoController {

    private final TipoTrabajoService servicio;

    public TipoTrabajoController(TipoTrabajoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    List<TipoTrabajoResponse> listar() {
        return servicio.listar();
    }
}
