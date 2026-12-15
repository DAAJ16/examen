package ec.edu.itq.centrocopiado.pedidos.soap;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

/** Spring-WS convierte esta excepción en un SOAP Fault. CLIENT indica que el error es de quien consulta. */
@SoapFault(faultCode = FaultCode.CLIENT, locale = "es")
public class PedidoNoEncontradoFault extends RuntimeException {

    public PedidoNoEncontradoFault(String mensaje) {
        super(mensaje);
    }
}
