package br.com.marcossousa.sac.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.marcossousa.sac.dominio.Indicadores.Dimensao;
import java.util.List;
import org.junit.jupiter.api.Test;

class IndicadoresTest {

    // 5 chamados pensados para que cada indicador tenha um resultado fácil de conferir à mão
    private static final List<Chamado> AMOSTRA = LeitorCsv.lerLinhas(List.of(
            "id_chamado,data_abertura,canal,categoria,agente,status,tempo_resolucao_horas,nota_satisfacao",
            "1,2026-06-10 09:00,WhatsApp,Entrega atrasada,Ana,Resolvido,30,2",
            "2,2026-06-10 10:00,Telefone,Elogio,Ana,Resolvido,2,5",
            "3,2026-07-10 09:00,WhatsApp,Entrega atrasada,Bruno,Reaberto,40,1",
            "4,2026-07-10 10:00,E-mail,Elogio,Bruno,Resolvido,6,",
            "5,2026-07-10 11:00,WhatsApp,Entrega atrasada,Bruno,Em andamento,,"));

    @Test
    void resumoDaAmostra() {
        var r = Indicadores.resumo(AMOSTRA, 24);

        assertEquals(5, r.chamados());
        assertEquals(1, r.emAndamento());
        assertEquals(19.5, r.tempoMedioHoras(), 1e-9);      // (30 + 2 + 40 + 6) / 4
        assertEquals(50.0, r.pctNoSla(), 1e-9);             // 2 de 4 finalizados em até 24h
        assertEquals(60.0, r.pctRespondeuPesquisa(), 1e-9); // 3 de 5 deram nota
        assertEquals(100.0 / 3, r.csat(), 1e-9);            // 1 nota >= 4 entre 3 notas
        assertEquals(20.0, r.pctReabertura(), 1e-9);        // 1 de 5
    }

    @Test
    void csatIgnoraQuemNaoRespondeuAPesquisa() {
        var elogio = Indicadores.porGrupo(AMOSTRA, Dimensao.CATEGORIA, 24).stream()
                .filter(l -> l.grupo().equals("Elogio")).findFirst().orElseThrow();

        // dois elogios, só um com nota (5): CSAT de 100%, e não de 50%
        assertEquals(2, elogio.resumo().chamados());
        assertEquals(100.0, elogio.resumo().csat(), 1e-9);
    }

    @Test
    void slaMaiorMudaOResultado() {
        assertEquals(100.0, Indicadores.resumo(AMOSTRA, 48).pctNoSla(), 1e-9);
    }

    @Test
    void agrupaPorMesEmOrdemCronologica() {
        var meses = Indicadores.porGrupo(AMOSTRA, Dimensao.MES, 24);

        assertEquals(List.of("2026-06", "2026-07"), meses.stream().map(l -> l.grupo()).toList());
        assertEquals(List.of(2, 3), meses.stream().map(l -> l.resumo().chamados()).toList());
    }

    @Test
    void ofensoresSaoAsCategoriasComMenosDaMetadeNoSla() {
        var ofensores = Indicadores.ofensores(AMOSTRA, 24);

        assertEquals(List.of("Entrega atrasada"), ofensores.stream().map(l -> l.grupo()).toList());
    }

    @Test
    void semChamadosOsPercentuaisFicamVazios() {
        var r = Indicadores.resumo(List.of(), 24);

        assertEquals(0, r.chamados());
        assertNull(r.pctNoSla());
        assertNull(r.csat());
    }

    @Test
    void dimensaoInvalidaGeraErro() {
        assertEquals(Dimensao.AGENTE, Dimensao.de("Agente"));
        assertThrows(IllegalArgumentException.class, () -> Dimensao.de("cor"));
    }
}
