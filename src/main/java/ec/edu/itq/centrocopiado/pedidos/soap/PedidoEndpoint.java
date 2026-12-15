package ec.edu.itq.centrocopiado.pedidos.soap;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import ec.edu.itq.centrocopiado.base.error.RecursoNoEncontradoException;
import ec.edu.itq.centrocopiado.pedidos.servicio.PedidoService;

/** Operación SOAP consultarPedidoPorCodigo. Usa el MISMO PedidoService que la API REST. */
@Endpoint
public class PedidoEndpoint {

    private final PedidoService servicio;

    public PedidoEndpoint(PedidoService servicio) {
        this.servicio = servicio;
    }

    @PayloadRoot(namespace = SoapConfig.NAMESPACE, localPart = "consultarPedidoPorCodigoRequest")
    @ResponsePayload
    public ConsultarPedidoPorCodigoResponse consultarPedidoPorCodigo(
            @RequestPayload ConsultarPedidoPorCodigoRequest peticion) {
        try {
            return new ConsultarPedidoPorCodigoResponse(PedidoSoap.de(servicio.buscarPorCodigo(peticion.getCodigo())));
        } catch (RecursoNoEncontradoException ex) {
            throw new PedidoNoEncontradoFault(ex.getMessage());
        }
    }
}
