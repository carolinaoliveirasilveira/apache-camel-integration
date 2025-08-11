package com.apachecamel;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.http.HttpConstants;
import org.apache.camel.http.base.HttpOperationFailedException;
import org.springframework.stereotype.Component;

@Component
public class IntegracaoTransportadora2 extends RouteBuilder {
    @Override
    public void configure() throws Exception {

        onException(Exception.class)
                .useOriginalMessage()
                .handled(true)
                .to("file:{{diretorioTransportadora2Erro}}?fileName=erro_${file:name}")
                .process(exchange -> {

                    var excecao = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
                    if (excecao instanceof HttpOperationFailedException) {
                        HttpOperationFailedException httpEx = (HttpOperationFailedException) excecao;
                        exchange.getMessage().setBody("Erro na comunicação com a transportadora: " + httpEx.getResponseBody());
                    } else {
                        exchange.getMessage().setBody("Erro desconhecido: " + excecao.getMessage());
                    }
                })
                .log("Arquivo de erro movido para {{diretorioTransportadora2Erro}}");

        from("direct:transportadora2")
                .routeId("integracao-arquivo-transportadora2")
                .throttle(1).timePeriodMillis(5000).asyncDelayed()
                .log("Transportadora 2 - Enviando via HTTP POST.")
                .setHeader(HttpConstants.HTTP_METHOD, constant("POST"))
                .setHeader(HttpConstants.CONTENT_TYPE, constant("application/xml"))
                .toD("http://{{urlApiTransportadora2}}/nfes")  // Envia para a URL configurada
                .log("Mensagem enviada para a Transportadora 2 com sucesso");
    }
}