package ec.edu.itq.centrocopiado.pedidos.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "consultarPedidoPorCodigoResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class ConsultarPedidoPorCodigoResponse {

    @XmlElement(required = true)
    private PedidoSoap pedido;

    /** JAXB necesita un constructor vacío. */
    public ConsultarPedidoPorCodigoResponse() {
    }

    public ConsultarPedidoPorCodigoResponse(PedidoSoap pedido) {
        this.pedido = pedido;
    }

    public PedidoSoap getPedido() {
        return pedido;
    }
}
