package br.com.marcossousa.sac.dominio;

import java.time.LocalDateTime;

/**
 * Um chamado de SAC / pós-venda.
 *
 * @param tempoResolucaoHoras vazio (null) enquanto o chamado está em andamento
 * @param nota                de 1 a 5; vazio (null) quando o cliente não respondeu a pesquisa
 */
public record Chamado(
        int id,
        LocalDateTime dataAbertura,
        String canal,
        String categoria,
        String agente,
        String status,
        Double tempoResolucaoHoras,
        Integer nota) {

    public static final String EM_ANDAMENTO = "Em andamento";
    public static final String RESOLVIDO = "Resolvido";
    public static final String REABERTO = "Reaberto";

    public boolean emAndamento() {
        return EM_ANDAMENTO.equals(status);
    }

    /** Mês de abertura no formato AAAA-MM. */
    public String mes() {
        return dataAbertura.toLocalDate().toString().substring(0, 7);
    }
}
