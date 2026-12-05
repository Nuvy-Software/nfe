package com.fincatto.documentofiscal.dce.webservices;

import com.fincatto.documentofiscal.DFUnidadeFederativa;
import com.fincatto.documentofiscal.dce.DCeConfig;
import com.fincatto.documentofiscal.dce.DCeEndpoint;
import com.fincatto.documentofiscal.utils.DFHttpClient;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.concurrent.atomic.AtomicReference;

public class DCeWSClientTest {

    private static final String RESPOSTA_STATUS = "<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\"><soap:Body>"
            + "<dceStatusServicoResult xmlns=\"http://www.portalfiscal.inf.br/dce/wsdl/DCeStatusServico\">"
            + "<retConsStatServDCe xmlns=\"http://www.portalfiscal.inf.br/dce\" versao=\"1.00\"><cStat>107</cStat></retConsStatServDCe>"
            + "</dceStatusServicoResult></soap:Body></soap:Envelope>";

    private HttpServer servidor;
    private DFHttpClient httpClient;
    private DCeWSClient client;

    @BeforeEach
    public void criaCliente() throws Exception {
        final DCeConfig config = new DCeConfigTeste();
        this.httpClient = new DFHttpClient(SSLContext.getDefault(), config);
        this.client = new DCeWSClient(config, this.httpClient);
    }

    @AfterEach
    public void encerraClienteEServidor() throws IOException {
        this.httpClient.close();
        if (this.servidor != null) {
            this.servidor.stop(0);
        }
    }

    @Test
    public void deveEnviarEnvelopeSoap12ComDceDadosMsgEActionDoEndpoint() throws Exception {
        final AtomicReference<String> contentType = new AtomicReference<>();
        final AtomicReference<String> corpo = new AtomicReference<>();
        final String url = this.iniciarServidor(exchange -> {
            contentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));
            corpo.set(lerCorpo(exchange));
            responder(exchange, 200, RESPOSTA_STATUS);
        });

        this.client.sendReceive(DCeEndpoint.STATUS_SERVICO, url, "<consStatServDCe/>");

        Assertions.assertEquals("application/soap+xml; charset=UTF-8; action=\"" + DCeEndpoint.STATUS_SERVICO.getSoapAction() + "\"", contentType.get());
        Assertions.assertTrue(corpo.get().contains("xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\""));
        Assertions.assertTrue(corpo.get().contains("<dceDadosMsg xmlns=\"" + DCeEndpoint.STATUS_SERVICO.getWsdlNamespace() + "\"><consStatServDCe/></dceDadosMsg>"));
    }

    @Test
    public void deveEnviarDceDadosMsgZipComOConteudoBase64() throws Exception {
        final AtomicReference<String> corpo = new AtomicReference<>();
        final String url = this.iniciarServidor(exchange -> {
            corpo.set(lerCorpo(exchange));
            responder(exchange, 200, RESPOSTA_STATUS);
        });

        this.client.sendReceiveZip(DCeEndpoint.AUTORIZACAO, url, "H4sIAAAAAAAA/w==");

        Assertions.assertTrue(corpo.get().contains("<dceDadosMsgZip xmlns=\"" + DCeEndpoint.AUTORIZACAO.getWsdlNamespace() + "\">H4sIAAAAAAAA/w==</dceDadosMsgZip>"));
    }

    @Test
    public void deveDevolverSomenteOXmlDeNegocioDaResposta() throws Exception {
        final String url = this.iniciarServidor(exchange -> responder(exchange, 200, RESPOSTA_STATUS));

        final String resposta = this.client.sendReceive(DCeEndpoint.STATUS_SERVICO, url, "<consStatServDCe/>");

        Assertions.assertTrue(resposta.startsWith("<retConsStatServDCe"));
        Assertions.assertTrue(resposta.contains("<cStat>107</cStat>"));
        Assertions.assertFalse(resposta.contains("dceStatusServicoResult"));
    }

    @Test
    public void deveConverterSoapFaultEmIllegalStateException() throws Exception {
        final String fault = "<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\"><soap:Body><soap:Fault>"
                + "<soap:Code><soap:Value>soap:Receiver</soap:Value></soap:Code>"
                + "<soap:Reason><soap:Text xml:lang=\"pt\">Servico Paralisado</soap:Text></soap:Reason>"
                + "</soap:Fault></soap:Body></soap:Envelope>";
        final String url = this.iniciarServidor(exchange -> responder(exchange, 500, fault));

        final IllegalStateException e = Assertions.assertThrows(IllegalStateException.class,
                () -> this.client.sendReceive(DCeEndpoint.STATUS_SERVICO, url, "<consStatServDCe/>"));

        Assertions.assertTrue(e.getMessage().startsWith("Falha ao invocar Web Service da DC-e (STATUS_SERVICO, " + url + "): "));
        Assertions.assertTrue(e.getMessage().contains("Servico Paralisado"));
    }

    private String iniciarServidor(final HttpHandler handler) throws IOException {
        this.servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        this.servidor.createContext("/", handler);
        this.servidor.start();
        return "http://localhost:" + this.servidor.getAddress().getPort() + "/";
    }

    private static void responder(final HttpExchange exchange, final int statusCode, final String corpo) throws IOException {
        final byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String lerCorpo(final HttpExchange exchange) {
        try (InputStream entrada = exchange.getRequestBody()) {
            final ByteArrayOutputStream saida = new ByteArrayOutputStream();
            final byte[] buffer = new byte[1024];
            int lidos;
            while ((lidos = entrada.read(buffer)) != -1) {
                saida.write(buffer, 0, lidos);
            }
            return new String(saida.toByteArray(), StandardCharsets.UTF_8);
        } catch (final IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static class DCeConfigTeste extends DCeConfig {
        @Override
        public DFUnidadeFederativa getCUF() {
            return DFUnidadeFederativa.PR;
        }

        @Override
        public KeyStore getCertificadoKeyStore() {
            return null;
        }

        @Override
        public String getCertificadoSenha() {
            return null;
        }

        @Override
        public KeyStore getCadeiaCertificadosKeyStore() {
            return null;
        }

        @Override
        public String getCadeiaCertificadosSenha() {
            return null;
        }
    }
}
