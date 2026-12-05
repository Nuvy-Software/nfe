package com.fincatto.documentofiscal.dce.webservices;

import com.fincatto.documentofiscal.DFLog;
import com.fincatto.documentofiscal.dce.DCeConfig;
import com.fincatto.documentofiscal.dce.DCeEndpoint;
import com.fincatto.documentofiscal.dce.classes.DCe;
import com.fincatto.documentofiscal.dce.classes.envio.DCeEnvioRetorno;
import com.fincatto.documentofiscal.dce.classes.envio.DCeEnvioRetornoDados;
import com.fincatto.documentofiscal.utils.DFAssinaturaDigital;
import com.fincatto.documentofiscal.dce.validadores.DCeXMLValidador;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

/**
 * Cliente do WS DCeAutorizacao. Recebe a DC-e nao assinada,
 * aplica a assinatura digital, valida contra o XSD oficial,
 * compacta em GZip+Base64 (conforme variante DCeAutorizacaoZip)
 * e envia para o ambiente nacional.
 */
class WSAutorizacao implements DFLog {

    private final DCeConfig config;
    private final DCeWSClient client;

    WSAutorizacao(final DCeConfig config, final DCeWSClient client) {
        this.config = config;
        this.client = client;
    }

    DCeEnvioRetornoDados envia(final DCe dce) throws Exception {
        final String xmlAssinado = new DFAssinaturaDigital(this.config).assinarDocumento(dce.toString(), "infDCe");
        final DCe dceAssinada = this.config.getPersister().read(DCe.class, xmlAssinado);
        return this.enviar(xmlAssinado, dceAssinada);
    }

    DCeEnvioRetornoDados enviaAssinado(final String xmlAssinado) throws Exception {
        final DCe dceAssinada = this.config.getPersister().read(DCe.class, xmlAssinado);
        return this.enviar(xmlAssinado, dceAssinada);
    }

    private DCeEnvioRetornoDados enviar(final String xmlAssinado, final DCe dceAssinada) throws Exception {
        DCeXMLValidador.validaDCe(xmlAssinado);
        this.getLogger().debug(xmlAssinado);

        final String conteudoCompactado = compactarGZipBase64(xmlAssinado);

        final String resposta = this.client.sendReceiveZip(DCeEndpoint.AUTORIZACAO, conteudoCompactado);
        this.getLogger().debug(resposta);
        final DCeEnvioRetorno retorno = this.config.getPersister().read(
                DCeEnvioRetorno.class, resposta);
        return new DCeEnvioRetornoDados(retorno, dceAssinada);
    }

    private static String compactarGZipBase64(final String xml) throws Exception {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            try (GZIPOutputStream gzipOutputStream = new GZIPOutputStream(byteArrayOutputStream)) {
                gzipOutputStream.write(xml.getBytes(StandardCharsets.UTF_8));
            }
            return Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
        }
    }
}
