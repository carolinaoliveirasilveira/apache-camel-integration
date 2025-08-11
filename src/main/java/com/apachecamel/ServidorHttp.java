
package com.apachecamel;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.support.builder.Namespaces;
import org.springframework.stereotype.Component;

import static org.apache.camel.Exchange.CONTENT_TYPE;

@Component
public class ServidorHttp extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        var ns = new Namespaces("ns", "http://www.portalfiscal.inf.br/nfe");

        restConfiguration()
            .component("platform-http")
            .host("0.0.0.0")
            .port(8080);

        rest("/nfes")
            .post()
            .to("direct:processarNfe");

        from("direct:processarNfe")
            .routeId("servidor-http")
            .setProperty("CNPJ", xpath("{{xpathCnpjTransportadora}}", ns))
            .setProperty("Pedido", xpath("{{xpathPedido}}", ns))
            .log("Servidor - CNPJ: ${exchangeProperty.CNPJ}; Pedido: ${exchangeProperty.Pedido}")
            .setHeader(CONTENT_TYPE, constant("application/json"))
            .setBody(constant("{\"status\":\"recebida\"}"));
    }
}
