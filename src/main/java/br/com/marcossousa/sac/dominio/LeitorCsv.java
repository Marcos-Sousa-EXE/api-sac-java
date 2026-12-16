package br.com.marcossousa.sac.dominio;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Lê o arquivo de chamados no mesmo formato do projeto analise-sac-varejo. */
public final class LeitorCsv {

    private static final String CABECALHO =
            "id_chamado,data_abertura,canal,categoria,agente,status,tempo_resolucao_horas,nota_satisfacao";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private LeitorCsv() {
    }

    public static List<Chamado> ler(InputStream entrada) throws IOException {
        try (var leitor = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            return lerLinhas(leitor.lines().toList());
        }
    }

    public static List<Chamado> lerLinhas(List<String> linhas) {
        if (linhas.isEmpty()) {
            throw new IllegalArgumentException("Arquivo vazio.");
        }
        var cabecalho = linhas.get(0).replace("﻿", "").trim();
        if (!cabecalho.equals(CABECALHO)) {
            throw new IllegalArgumentException("Cabeçalho inesperado: " + cabecalho);
        }

        var chamados = new ArrayList<Chamado>();
        for (int i = 1; i < linhas.size(); i++) {
            var linha = linhas.get(i);
            if (linha.isBlank()) {
                continue;
            }
            var c = linha.split(",", -1);
            if (c.length != 8) {
                throw new IllegalArgumentException(
                        "Linha " + (i + 1) + ": esperava 8 colunas, veio " + c.length + ".");
            }
            chamados.add(new Chamado(
                    Integer.parseInt(c[0]),
                    LocalDateTime.parse(c[1], FORMATO_DATA),
                    c[2], c[3], c[4], c[5],
                    c[6].isEmpty() ? null : Double.valueOf(c[6]),
                    c[7].isEmpty() ? null : Integer.valueOf(c[7])));
        }
        return chamados;
    }
}
