# Integração com Apache Camel 

Este projeto foi desenvolvido com o objetivo de **demonstrar como o Apache Camel pode ser usado na prática** para resolver um cenário simples de integração entre sistemas.

A ideia é mostrar como o Camel ajuda a processar arquivos XML, tomar decisões baseadas em conteúdo e realizar chamadas HTTP ou gravação de arquivos — tudo de forma organizada e com pouco código.

---

## O que o projeto faz

- Recebe arquivos XML de notas fiscais por:
    - Upload via diretório
    - Requisição HTTP (ex: via Insomnia/Postman)

- Lê o conteúdo do XML usando XPath

- Extrai o **CNPJ da transportadora** e decide qual rota seguir:
    - Se for **Transportadora 1**, grava o arquivo em um diretório local
    - Se for **Transportadora 2**, envia os dados via HTTP POST para uma API simulada

- Em caso de falha (como diretório inválido ou erro HTTP), move o arquivo para uma **pasta de erro** apropriada

---

## Tecnologias e dependências

- **Apache Camel 4.11.0**
    - camel-file
    - camel-http
    - camel-xpath
- **Spring Boot**
- Java 

---

## Estrutura das rotas Camel

| Rota                         | Descrição                                        |
|-----------------------------|--------------------------------------------------|
| `direct:testarTransportadora2` | Salva XML enviado via HTTP                     |
| `file:entrada/`              | Rota principal: processa arquivos XML do disco  |
| `direct:transportadora1`     | Grava o XML em um diretório local               |
| `direct:transportadora2`     | Envia o XML para uma API HTTP                   |
| `direct:processarNfe`        | Simula um servidor HTTP que responde com JSON   |

---

## Como testar

1. Clone o projeto e abra em uma IDE.
2. Rode a aplicação com Spring Boot.
3. Envie um XML para teste:
    - Copiando para o diretório de entrada (`C:/camel/entrada/`)
    - Ou via POST para `http://localhost:8080/teste/enviarNfe`

---

## Exemplo de XML

```xml
<nfeProc xmlns="http://www.portalfiscal.inf.br/nfe">
  <transp>
    <transporta>
      <CNPJ>1</CNPJ>
    </transporta>
  </transp>
  <infAdic>
    <obsCont xCampo="PEDIDO1">
      <xTexto>12345</xTexto>
    </obsCont>
  </infAdic>
</nfeProc>

```
Altere o CNPJ para 1 ou 2 para simular o envio para diferentes transportadoras.

---

## Desenvolvedora

**Carolina Oliveira Silveira**  
Desenvolvedora Back-end | Estudante de Análise e Desenvolvimento de Sistemas

- [LinkedIn](https://www.linkedin.com/in/carolinaoliveirasilveira/)
- carolinaoliveirasilveira@outlook.com

