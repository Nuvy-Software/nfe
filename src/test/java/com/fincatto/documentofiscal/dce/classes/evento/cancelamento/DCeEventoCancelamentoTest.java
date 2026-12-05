package com.fincatto.documentofiscal.dce.classes.evento.cancelamento;

import com.fincatto.documentofiscal.dce.FabricaDeObjetosFakeDCe;
import com.fincatto.documentofiscal.dce.validadores.DCeXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DCeEventoCancelamentoTest {

    @Test
    public void deveSerializarEventoCancelamento() {
        final String xml = FabricaDeObjetosFakeDCe.getEventoCancelamento().toString();
        Assertions.assertTrue(xml.contains("<descEvento>Cancelamento</descEvento>"));
        Assertions.assertTrue(xml.contains("<nProt>1412500000000010</nProt>"));
        Assertions.assertTrue(xml.contains("<xJust>Cancelamento por erro de digitacao no destinatario do envio</xJust>"));
    }

    @Test
    public void deveValidarContraXSDOficial() throws Exception {
        // O XSD evCancDCe nao define atributo versao (ele esta em detEvento/versaoEvento).
        final String xml = "<evCancDCe xmlns=\"http://www.portalfiscal.inf.br/dce\">"
                + "<descEvento>Cancelamento</descEvento>"
                + "<nProt>1412500000000010</nProt>"
                + "<xJust>Cancelamento por erro de digitacao no destinatario do envio</xJust>"
                + "</evCancDCe>";
        Assertions.assertTrue(DCeXMLValidador.validaEventoCancelamentoDCe(xml));
    }

    @Test
    public void naoDeveAceitarJustificativaCurta() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            new DCeEventoCancelamento().setJustificativa("curta");
        });
    }

    @Test
    public void naoDeveAceitarProtocoloInvalido() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            new DCeEventoCancelamento().setNumeroProtocolo("123");
        });
    }
}
