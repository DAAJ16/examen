package ec.edu.itq.centrocopiado.pedidos.soap;

import java.math.BigDecimal;

import ec.edu.itq.centrocopiado.pedidos.dto.PedidoResponse;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;

/** El pedido en XML. El orden de los campos es el mismo del archivo pedidos.xsd. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "pedido", propOrder = {
        "codigo", "clienteNombre", "tipoTrabajo", "precioUnitario", "cantidad", "fechaPedido", "total", "estado"})
public class PedidoSoap {

    private String codigo;
    private String clienteNombre;
    private String tipoTrabajo;
    private BigDecimal precioUnitario;
    private int cantidad;
    /** Texto en formato AAAA-MM-DD, que es justo lo que pide xs:date. */
    @XmlSchemaType(name = "date")
    private String fechaPedido;
    private BigDecimal total;
    private String estado;

    /** JAXB necesita un constructor vacío. */
    public PedidoSoap() {
    }

    static PedidoSoap de(PedidoResponse p) {
        PedidoSoap xml = new PedidoSoap();
        xml.codigo = p.codigo();
        xml.clienteNombre = p.clienteNombre();
        xml.tipoTrabajo = p.tipoTrabajoNombre();
        xml.precioUnitario = p.precioUnitario();
        xml.cantidad = p.cantidad();
        xml.fechaPedido = p.fechaPedido().toString();
        xml.total = p.total();
        xml.estado = p.estado().name();
        return xml;
    }
}
