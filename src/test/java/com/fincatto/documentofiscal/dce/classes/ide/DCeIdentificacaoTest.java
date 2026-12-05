package com.fincatto.documentofiscal.dce.classes.ide;

import com.fincatto.documentofiscal.dce.FabricaDeObjetosFakeDCe;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DCeIdentificacaoTest {

    @Test
    public void deveSerializarIdentificacao() {
        final String xml = FabricaDeObjetosFakeDCe.getIdentificacao().toString();
        Assertions.assertTrue(xml.contains("<ide xmlns=\"http://www.portalfiscal.inf.br/dce\">"));
        Assertions.assertTrue(xml.contains("<cUF>41</cUF>"));
        Assertions.assertTrue(xml.contains("<cDC>123456</cDC>"));
        Assertions.assertTrue(xml.contains("<mod>99</mod>"));
        Assertions.assertTrue(xml.contains("<serie>1</serie>"));
        Assertions.assertTrue(xml.contains("<nDC>1</nDC>"));
        Assertions.assertTrue(xml.contains("<tpEmis>1</tpEmis>"));
        Assertions.assertTrue(xml.contains("<tpEmit>2</tpEmit>"));
        Assertions.assertTrue(xml.contains("<nSiteAutoriz>0</nSiteAutoriz>"));
        Assertions.assertTrue(xml.contains("<cDV>5</cDV>"));
        Assertions.assertTrue(xml.contains("<tpAmb>2</tpAmb>"));
        Assertions.assertTrue(xml.contains("<verProc>nuvy-1.0</verProc>"));
    }

    @Test
    public void naoDeveAceitarSerieInvalida() {
        final DCeIdentificacao ide = new DCeIdentificacao();
        Assertions.assertThrows(IllegalStateException.class, () -> {
            ide.setSerie("9999"); // > 3 digitos
        });
    }

    @Test
    public void naoDeveAceitarNumeroInvalido() {
        final DCeIdentificacao ide = new DCeIdentificacao();
        Assertions.assertThrows(IllegalStateException.class, () -> {
            ide.setNumero("0"); // pattern [1-9][0-9]{0,8}
        });
    }
}
