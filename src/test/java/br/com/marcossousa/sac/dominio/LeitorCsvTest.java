package br.com.marcossousa.sac.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class LeitorCsvTest {

    private static final String CABECALHO =
            "id_chamado,data_abertura,canal,categoria,agente,status,tempo_resolucao_horas,nota_satisfacao";

    @Test
    void leCamposVaziosComoNulos() {
        var chamados = LeitorCsv.lerLinhas(List.of(
                CABECALHO,
                "1001,2026-06-01 10:22,Chat do site,Pagamento/Estorno,Juliana Alves,Resolvido,18.0,",
                "1002,2026-06-01 14:11,WhatsApp,Entrega atrasada,Beatriz Lima,Em andamento,,"));

        assertEquals(2, chamados.size());
        assertEquals(18.0, chamados.get(0).tempoResolucaoHoras());
        assertNull(chamados.get(0).nota());
        assertNull(chamados.get(1).tempoResolucaoHoras());
        assertTrue(chamados.get(1).emAndamento());
        assertEquals(LocalDateTime.of(2026, 6, 1, 14, 11), chamados.get(1).dataAbertura());
        assertEquals("2026-06", chamados.get(1).mes());
    }

    @Test
    void recusaCabecalhoDiferente() {
        assertThrows(IllegalArgumentException.class, () -> LeitorCsv.lerLinhas(List.of("id;categoria;agente")));
    }

    @Test
    void recusaLinhaComColunasFaltando() {
        var erro = assertThrows(IllegalArgumentException.class,
                () -> LeitorCsv.lerLinhas(List.of(CABECALHO, "1001,2026-06-01 10:22,Chat")));
        assertTrue(erro.getMessage().contains("Linha 2"));
    }

    @Test
    void baseCompletaBateComAAnaliseEmPython() throws IOException {
        // mesmos números dos projetos analise-sac-varejo (Python), analise-chamados-csharp e dashboard-sac
        try (var entrada = getClass().getResourceAsStream("/dados/chamados_pos_venda.csv")) {
            var r = Indicadores.resumo(LeitorCsv.ler(entrada), 24);

            assertEquals(1368, r.chamados());
            assertEquals(17.9, arredonda(r.tempoMedioHoras()));
            assertEquals(70.9, arredonda(r.pctNoSla()));
            assertEquals(55.2, arredonda(r.csat()));
            assertEquals(5.0, arredonda(r.pctReabertura()));
        }
    }

    private static double arredonda(double valor) {
        return Math.round(valor * 10) / 10.0;
    }
}
