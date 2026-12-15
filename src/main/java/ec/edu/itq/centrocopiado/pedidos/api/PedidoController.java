package ec.edu.itq.centrocopiado.pedidos.api;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import ec.edu.itq.centrocopiado.pedidos.dto.PaginaResponse;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoRequest;
import ec.edu.itq.centrocopiado.pedidos.dto.PedidoResponse;
import ec.edu.itq.centrocopiado.pedidos.dto.ResumenResponse;
import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;
import ec.edu.itq.centrocopiado.pedidos.servicio.PedidoService;
import jakarta.validation.Valid;

/** Controller delgado: recibe HTTP, llama al Service y elige el código de respuesta. */
@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService servicio;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    PaginaResponse<PedidoResponse> listar(
            @RequestParam(defaultValue = "") String texto,
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        return servicio.listar(texto, estado, pagina, tamano);
    }

    @GetMapping("/resumen")
    ResumenResponse resumen() {
        return servicio.resumen();
    }

    @GetMapping("/{id}")
    PedidoResponse buscar(@PathVariable long id) {
        return servicio.buscarPorId(id);
    }

    /** 201 Created y la cabecera Location con la URL del pedido nuevo. */
    @PostMapping
    ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest datos) {
        PedidoResponse creado = servicio.crear(datos);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    PedidoResponse editar(@PathVariable long id, @Valid @RequestBody PedidoRequest datos) {
        return servicio.editar(id, datos);
    }

    /** 204 No Content. Que solo entre el administrador se decide en SeguridadConfig. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void eliminar(@PathVariable long id) {
        servicio.eliminar(id);
    }
}
