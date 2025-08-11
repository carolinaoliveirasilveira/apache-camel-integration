package com.apachecamel;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.support.builder.Namespaces;
import org.springframework.stereotype.Component;

@Component
public class IntegracaoArquivo extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        var ns = new Namespaces("ns", "http://www.portalfiscal.inf.br/nfe");

        rest("/teste")
                .post("/enviarNfe")
                .consumes("application/xml")
                .to("direct:testarTransportadora2");

        from("direct:testarTransportadora2")
                .routeId("rota-teste-insomnia")
                .convertBodyTo(String.class)
                .to("file:{{diretorioEntrada}}?fileName=teste.xml");

        from("file:{{diretorioEntrada}}?delay=5000")
                .routeId("integracao-arquivo")
                .log("Processando o arquivo: ${file:name}")
                .setProperty("CNPJ", xpath("{{xpathCnpjTransportadora}}", ns))
                .log("CNPJ extraído: ${exchangeProperty.CNPJ}")
                .choice()
                .when(exchangeProperty("CNPJ").isEqualTo("1"))
                .to("direct:transportadora1")
                .when(exchangeProperty("CNPJ").isEqualTo("2"))
                .to("direct:transportadora2")
                .otherwise()
                .log("CNPJ não reconhecido! Movendo para diretório de erro...")
                .to("file:{{diretorioEntrada}}/.camel")
                .end();
    }
}
