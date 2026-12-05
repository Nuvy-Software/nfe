package com.fincatto.documentofiscal.dce.classes.endereco;

import com.fincatto.documentofiscal.dce.FabricaDeObjetosFakeDCe;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DCeEnderecoEmitenteTest {

    @Test
    public void deveSerializarEnderecoEmitente() {
        final String xml = FabricaDeObjetosFakeDCe.getEnderecoEmitente().toString();
        Assertions.assertTrue(xml.contains("<xLgr>Rua Sao Paulo</xLgr>"));
        Assertions.assertTrue(xml.contains("<UF>PR</UF>"));
        Assertions.assertTrue(xml.contains("<nro>123</nro>"));
        Assertions.assertTrue(xml.contains("<xCpl>Sala 1</xCpl>"));
        Assertions.assertTrue(xml.contains("<cMun>4106902</cMun>"));
        Assertions.assertTrue(xml.contains("<UF>PR</UF>"));
        Assertions.assertTrue(xml.contains("<CEP>80010000</CEP>"));
        Assertions.assertTrue(xml.contains("<cPais>1058</cPais>"));
        Assertions.assertTrue(xml.contains("<xPais>Brasil</xPais>"));
    }

    @Test
    public void naoDeveAceitarLogradouroCurto() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            new DCeEnderecoEmitente().setLogradouro("X");
        });
    }

    @Test
    public void naoDeveAceitarCepInvalido() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            new DCeEnderecoEmitente().setCep("123");
        });
    }
}
