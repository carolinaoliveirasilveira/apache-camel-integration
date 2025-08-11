package com.apachecamel;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.file.GenericFileOperationFailedException;
import org.springframework.stereotype.Component;

@Component
public class IntegracaoTransportadora1 extends RouteBuilder {
    @Override
    public void configure() throws Exception {

        onException(GenericFileOperationFailedException.class)
                .useOriginalMessage()
                .handled(true)
                .maximumRedeliveries(5)
                //.redeliveryDelay(5000)
                .to("file:{{diretorioTransportadora1Erro}}");


        from("direct:transportadora1")
                .routeId("integracao-arquivo-transportadora1")
                .throttle(1).timePeriodMillis(5000).asyncDelayed()
                .log("Transportadora 1 - Movendo arquivo.")
                .setBody(constant("Um teste"))
                .to("file:{{diretorioTransportadora1}}?fileName=${date:now:HHmmss}_${file:name}");

    }
}
