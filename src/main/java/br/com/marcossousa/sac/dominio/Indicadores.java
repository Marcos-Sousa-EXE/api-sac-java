package br.com.marcossousa.sac.dominio;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Indicadores de um SAC, com as mesmas regras dos projetos em Python, C# e JavaScript:
 * <ul>
 *   <li>tempo médio e % no SLA consideram só chamados finalizados;</li>
 *   <li>CSAT = % de notas 4 e 5 entre quem respondeu a pesquisa;</li>
 *   <li>percentuais vão de 0 a 100 e ficam vazios (null) quando não há base para o cálculo.</li>
 * </ul>
 */
public final class Indicadores {

    public static final double SLA_PADRAO_HORAS = 24;

    private Indicadores() {
    }

    public record Resumo(
            int chamados,
            int emAndamento,
            Double tempoMedioHoras,
            Double pctNoSla,
            Double pctRespondeuPesquisa,
            Double csat,
            Double notaMedia,
            Double pctReabertura) {
    }

    public record LinhaGrupo(String grupo, Resumo resumo) {
    }

    /** Dimensões aceitas para agrupar os chamados. */
    public enum Dimensao {
        CATEGORIA(Chamado::categoria),
        CANAL(Chamado::canal),
        AGENTE(Chamado::agente),
        MES(Chamado::mes);

        private final Function<Chamado, String> chave;

        Dimensao(Function<Chamado, String> chave) {
            this.chave = chave;
        }

        public static Dimensao de(String texto) {
            for (var d : values()) {
                if (d.name().equalsIgnoreCase(texto)) {
                    return d;
                }
            }
            throw new IllegalArgumentException(
                    "Dimensão inválida: '" + texto + "'. Use categoria, canal, agente ou mes.");
        }
    }

    public static Resumo resumo(Collection<Chamado> chamados, double slaHoras) {
        var finalizados = chamados.stream().filter(c -> !c.emAndamento()).toList();
        var notas = chamados.stream().map(Chamado::nota).filter(n -> n != null).toList();

        return new Resumo(
                chamados.size(),
                chamados.size() - finalizados.size(),
                media(finalizados.stream().map(Chamado::tempoResolucaoHoras).toList()),
                pct(finalizados.stream().filter(c -> c.tempoResolucaoHoras() <= slaHoras).count(), finalizados.size()),
                pct(notas.size(), chamados.size()),
                pct(notas.stream().filter(n -> n >= 4).count(), notas.size()),
                media(notas.stream().map(Integer::doubleValue).toList()),
                pct(chamados.stream().filter(c -> Chamado.REABERTO.equals(c.status())).count(), chamados.size()));
    }

    /** Resumo por grupo, em ordem alfabética (ou cronológica, no caso do mês). */
    public static List<LinhaGrupo> porGrupo(Collection<Chamado> chamados, Dimensao dimensao, double slaHoras) {
        Map<String, List<Chamado>> grupos = chamados.stream()
                .collect(Collectors.groupingBy(dimensao.chave, TreeMap::new, Collectors.toList()));
        return grupos.entrySet().stream()
                .map(e -> new LinhaGrupo(e.getKey(), resumo(e.getValue(), slaHoras)))
                .toList();
    }

    /** Categorias com menos da metade dos chamados finalizados dentro do SLA, da pior para a melhor. */
    public static List<LinhaGrupo> ofensores(Collection<Chamado> chamados, double slaHoras) {
        return porGrupo(chamados, Dimensao.CATEGORIA, slaHoras).stream()
                .filter(l -> l.resumo().pctNoSla() != null && l.resumo().pctNoSla() < 50)
                .sorted(Comparator.comparing(l -> l.resumo().pctNoSla()))
                .toList();
    }

    private static Double media(List<Double> valores) {
        return valores.isEmpty() ? null : valores.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
    }

    private static Double pct(long parte, long total) {
        return total == 0 ? null : 100.0 * parte / total;
    }
}
