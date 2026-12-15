package ec.edu.itq.centrocopiado.pedidos.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "consultarPedidoPorCodigoRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class ConsultarPedidoPorCodigoRequest {

    @XmlElement(required = true)
    private String codigo;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}
