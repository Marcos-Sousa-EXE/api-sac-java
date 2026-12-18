package br.com.marcossousa.sac.web;

import java.util.List;

/** Uma página de resultados. A numeração das páginas começa em 0. */
public record Pagina<T>(List<T> itens, int pagina, int tamanho, int totalItens, int totalPaginas) {

    public static <T> Pagina<T> de(List<T> todos, int pagina, int tamanho) {
        int total = todos.size();
        int inicio = Math.min(pagina * tamanho, total);
        int fim = Math.min(inicio + tamanho, total);
        int totalPaginas = (total + tamanho - 1) / tamanho;
        return new Pagina<>(todos.subList(inicio, fim), pagina, tamanho, total, totalPaginas);
    }
}
