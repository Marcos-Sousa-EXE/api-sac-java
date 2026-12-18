package br.com.marcossousa.sac.repositorio;

import br.com.marcossousa.sac.dominio.Chamado;
import br.com.marcossousa.sac.dominio.LeitorCsv;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

/**
 * Guarda os chamados em memória. Na inicialização carrega os 1.368 chamados de exemplo
 * do CSV; os chamados criados pela API ficam só enquanto a aplicação estiver rodando.
 */
@Repository
public class ChamadoRepositorio {

    private final List<Chamado> chamados = new CopyOnWriteArrayList<>();

    public ChamadoRepositorio() {
        try (var entrada = new ClassPathResource("dados/chamados_pos_venda.csv").getInputStream()) {
            chamados.addAll(LeitorCsv.ler(entrada));
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível carregar a base de chamados.", e);
        }
    }

    public List<Chamado> buscar(FiltroChamados filtro) {
        return chamados.stream().filter(filtro::aceita).toList();
    }

    public Optional<Chamado> porId(int id) {
        return chamados.stream().filter(c -> c.id() == id).findFirst();
    }

    public synchronized Chamado adicionar(Chamado semId) {
        int proximoId = chamados.stream().mapToInt(Chamado::id).max().orElse(1000) + 1;
        var novo = new Chamado(proximoId, semId.dataAbertura(), semId.canal(), semId.categoria(),
                semId.agente(), semId.status(), semId.tempoResolucaoHoras(), semId.nota());
        chamados.add(novo);
        return novo;
    }
}
