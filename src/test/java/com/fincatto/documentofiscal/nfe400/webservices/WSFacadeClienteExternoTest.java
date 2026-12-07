package com.fincatto.documentofiscal.nfe400.webservices;

import com.fincatto.documentofiscal.nfe.NFeConfig;
import com.fincatto.documentofiscal.nfe400.NFeConfigFake;
import com.fincatto.documentofiscal.nfe400.classes.nota.consulta.NFNotaConsultaRetorno;
import com.fincatto.documentofiscal.utils.DFHttpClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Extensao Nuvy: o construtor {@link WSFacade#WSFacade(NFeConfig, DFHttpClient)} usa o cliente HTTP recebido.
 */
class WSFacadeClienteExternoTest {

    private static final String CHAVE_SP = "35260112345678000195550010000000011000000011";

    private static final String RESPOSTA_CONSULTA = "<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\"><soap:Body>"
            + "<nfeResultMsg xmlns=\"http://www.portalfiscal.inf.br/nfe/wsdl/NFeConsultaProtocolo4\">"
            + "<retConsSitNFe xmlns=\"http://www.portalfiscal.inf.br/nfe\" versao=\"4.00\">"
            + "<tpAmb>2</tpAmb><verAplic>TESTE</verAplic><cStat>100</cStat><xMotivo>Autorizado o uso da NF-e</xMotivo>"
            + "<cUF>35</cUF><dhRecbto>2026-01-10T10:00:00-03:00</dhRecbto><chNFe>" + CHAVE_SP + "</chNFe>"
            + "</retConsSitNFe></nfeResultMsg></soap:Body></soap:Envelope>";

    private static class ClienteSimulado extends DFHttpClient {
        final AtomicReference<String> endpoint = new AtomicReference<>();
        final AtomicReference<String> action = new AtomicReference<>();
        final AtomicBoolean fechado = new AtomicBoolean(false);

        ClienteSimulado(final NFeConfig config) throws Exception {
            super(SSLContext.getDefault(), config);
        }

        @Override
        public String postSoap(final String endpoint, final String soapAction, final String envelopeXml) {
            this.endpoint.set(endpoint);
            this.action.set(soapAction);
            return RESPOSTA_CONSULTA;
        }

        @Override
        public void close() throws IOException {
            this.fechado.set(true);
            super.close();
        }
    }

    // Prova que a consulta passa pelo cliente injetado (e nao por um cliente criado internamente).
    @Test
    void deveConsultarNotaPeloClienteRecebido() throws Exception {
        final NFeConfig config = new NFeConfigFake();
        final ClienteSimulado cliente = new ClienteSimulado(config);
        try (final WSFacade facade = new WSFacade(config, cliente)) {
            final NFNotaConsultaRetorno retorno = facade.consultaNota(CHAVE_SP);
            Assertions.assertEquals("100", retorno.getStatus());
        }
        Assertions.assertTrue(cliente.endpoint.get().contains("/ws/nfeconsultaprotocolo4.asmx"));
        Assertions.assertTrue(cliente.action.get().endsWith("nfeConsultaNF"));
    }

    // Quem entrega o cliente a fachada espera que fechar a fachada libere o pool dele.
    @Test
    void deveFecharOClienteRecebidoAoFecharAFachada() throws Exception {
        final NFeConfig config = new NFeConfigFake();
        final ClienteSimulado cliente = new ClienteSimulado(config);
        new WSFacade(config, cliente).close();
        Assertions.assertTrue(cliente.fechado.get());
    }
}
