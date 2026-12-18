package br.com.marcossousa.sac.repositorio;

import br.com.marcossousa.sac.dominio.Chamado;

/**
 * Filtros opcionais da busca. Campo vazio (null) significa "todos".
 *
 * @param mes no formato AAAA-MM, por exemplo 2026-11
 */
public record FiltroChamados(String mes, String categoria, String canal, String agente, String status) {

    public static final FiltroChamados TODOS = new FiltroChamados(null, null, null, null, null);

    public boolean aceita(Chamado c) {
        return igual(mes, c.mes())
                && igual(categoria, c.categoria())
                && igual(canal, c.canal())
                && igual(agente, c.agente())
                && igual(status, c.status());
    }

    private static boolean igual(String filtro, String valor) {
        return filtro == null || filtro.isBlank() || filtro.equalsIgnoreCase(valor);
    }
}
