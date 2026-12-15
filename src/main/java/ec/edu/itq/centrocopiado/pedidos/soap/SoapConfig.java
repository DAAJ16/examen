package ec.edu.itq.centrocopiado.pedidos.soap;

import java.io.IOException;
import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurer;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Publica el servicio SOAP en /ws/pedidos y su contrato en /ws/pedidos?wsdl. */
@EnableWs
@Configuration
public class SoapConfig implements WsConfigurer {

    public static final String NAMESPACE = "http://itq.edu.ec/centro-copiado/pedidos";
    private static final String RUTA = "/ws/pedidos";

    /** Servlet que recibe todos los mensajes SOAP. */
    @Bean
    ServletRegistrationBean<MessageDispatcherServlet> servletSoap(ApplicationContext contexto) {
        var servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(contexto);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    /** Genera el WSDL a partir del XSD. El nombre del bean define la ruta /ws/pedidos.wsdl. */
    @Bean("pedidos")
    DefaultWsdl11Definition wsdl(XsdSchema esquemaPedidos) {
        var wsdl = new DefaultWsdl11Definition();
        wsdl.setPortTypeName("PedidosPort");
        wsdl.setServiceName("PedidosService");
        wsdl.setLocationUri(RUTA);
        wsdl.setTargetNamespace(NAMESPACE);
        wsdl.setSchema(esquemaPedidos);
        return wsdl;
    }

    @Bean
    XsdSchema esquemaPedidos() {
        return new SimpleXsdSchema(new ClassPathResource("pedidos.xsd"));
    }

    /** Rechaza con SOAP Fault las peticiones que no cumplen el XSD, por ejemplo un código sin formato. */
    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptores) {
        var validador = new PayloadValidatingInterceptor();
        validador.setXsdSchema(esquemaPedidos());
        validador.setValidateRequest(true);
        validador.setFaultStringOrReason("La petición no cumple el contrato del servicio");
        interceptores.add(validador);
    }

    /** Spring-WS publica el WSDL en /ws/pedidos.wsdl; este filtro permite pedirlo también como ?wsdl. */
    @Bean
    FilterRegistrationBean<OncePerRequestFilter> filtroWsdl() {
        var filtro = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain cadena) throws ServletException, IOException {
                if ("GET".equals(request.getMethod()) && "wsdl".equalsIgnoreCase(request.getQueryString())) {
                    request.getRequestDispatcher(RUTA + ".wsdl").forward(request, response);
                } else {
                    cadena.doFilter(request, response);
                }
            }
        };
        var registro = new FilterRegistrationBean<OncePerRequestFilter>(filtro);
        registro.addUrlPatterns(RUTA);
        return registro;
    }
}
