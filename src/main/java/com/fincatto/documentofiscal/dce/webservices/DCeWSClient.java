package com.fincatto.documentofiscal.dce.webservices;

import com.fincatto.documentofiscal.dce.DCeConfig;
import com.fincatto.documentofiscal.dce.DCeEndpoint;
import com.fincatto.documentofiscal.utils.DFHttpClient;
import com.fincatto.documentofiscal.utils.DFSoapEnvelope;
import com.fincatto.documentofiscal.utils.DFSoapFaultException;

import java.io.IOException;

/**
 * Cliente SOAP 1.2 generico para os Web Services da DC-e, sobre o {@link DFHttpClient}.
 *
 * <p>Embrulha o payload em {@code dceDadosMsg} (variante descompactada) ou
 * {@code dceDadosMsgZip} (GZip+Base64), envia o envelope e devolve o XML de negocio
 * ja desempacotado (ex.: {@code retConsStatServDCe}).</p>
 */
class DCeWSClient {

    private static final String DADOS_MSG = "dceDadosMsg";
    private static final String DADOS_MSG_ZIP = "dceDadosMsgZip";

    private final DCeConfig config;
    private final DFHttpClient httpClient;

    DCeWSClient(final DCeConfig config, final DFHttpClient httpClient) {
        this.config = config;
        this.httpClient = httpClient;
    }

    /**
     * Invoca o Web Service embrulhando o XML cru em {@code dceDadosMsg}.
     *
     * @param endpoint qual servico chamar
     * @param xmlPayload XML cru do payload
     * @return XML de negocio da resposta da SEFAZ (ex.: {@code retConsStatServDCe})
     */
    String sendReceive(final DCeEndpoint endpoint, final String xmlPayload) {
        return this.sendReceive(endpoint, endpoint.getUrl(this.config.getAmbiente()), xmlPayload);
    }

    /**
     * Invoca o Web Service embrulhando o conteudo GZip+Base64 em {@code dceDadosMsgZip}.
     *
     * @param endpoint qual servico chamar
     * @param conteudoGzipBase64 XML compactado em GZip e codificado em Base64
     * @return XML de negocio da resposta da SEFAZ
     */
    String sendReceiveZip(final DCeEndpoint endpoint, final String conteudoGzipBase64) {
        return this.sendReceiveZip(endpoint, endpoint.getUrl(this.config.getAmbiente()), conteudoGzipBase64);
    }

    // Sobrecargas com a URL explicita existem para o teste apontar para um servidor local.
    String sendReceive(final DCeEndpoint endpoint, final String url, final String xmlPayload) {
        return this.enviar(endpoint, url, DFSoapEnvelope.envelopar(endpoint.getWsdlNamespace(), DADOS_MSG, xmlPayload));
    }

    String sendReceiveZip(final DCeEndpoint endpoint, final String url, final String conteudoGzipBase64) {
        return this.enviar(endpoint, url, DFSoapEnvelope.envelopar(endpoint.getWsdlNamespace(), DADOS_MSG_ZIP, conteudoGzipBase64));
    }

    private String enviar(final DCeEndpoint endpoint, final String url, final String envelope) {
        try {
            // SEFAZ-PR responde soap:Body > dceXxxResult > retXxx: 1 nivel de wrapper.
            return DFSoapEnvelope.desempacotar(this.httpClient.postSoap(url, endpoint.getSoapAction(), envelope));
        } catch (final IOException | DFSoapFaultException e) {
            throw new IllegalStateException(
                    "Falha ao invocar Web Service da DC-e (" + endpoint.name() + ", " + url + "): " + e.getMessage(), e);
        }
    }
}
