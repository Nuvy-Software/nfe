package com.fincatto.documentofiscal.dce.classes.statusservico;

import com.fincatto.documentofiscal.DFAmbiente;
import com.fincatto.documentofiscal.DFUnidadeFederativa;
import com.fincatto.documentofiscal.dce.validadores.DCeXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DCeConsultaStatusServicoTest {

    @Test
    public void deveSerializarStatusServico() throws Exception {
        final DCeConsultaStatusServico consulta = new DCeConsultaStatusServico();
        consulta.setAmbiente(DFAmbiente.HOMOLOGACAO);
        consulta.setCodigoUF(DFUnidadeFederativa.PR);
        final String xml = consulta.toString();

        Assertions.assertTrue(xml.contains("<consStatServDCe versao=\"1.00\" xmlns=\"http://www.portalfiscal.inf.br/dce\"")
                || xml.contains("<consStatServDCe xmlns=\"http://www.portalfiscal.inf.br/dce\" versao=\"1.00\""));
        Assertions.assertTrue(xml.contains("versao=\"1.00\""));
        Assertions.assertTrue(xml.contains("<tpAmb>2</tpAmb>"));
        Assertions.assertTrue(xml.contains("<cUF>41</cUF>"));
        Assertions.assertTrue(xml.contains("<xServ>STATUS</xServ>"));

        Assertions.assertTrue(DCeXMLValidador.validaStatusServicoDCe(xml));
    }
}
