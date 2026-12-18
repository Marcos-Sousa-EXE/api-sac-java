package br.com.marcossousa.sac.web;

import br.com.marcossousa.sac.dominio.Indicadores;
import br.com.marcossousa.sac.dominio.Indicadores.Dimensao;
import br.com.marcossousa.sac.dominio.Indicadores.LinhaGrupo;
import br.com.marcossousa.sac.dominio.Indicadores.Resumo;
import br.com.marcossousa.sac.repositorio.ChamadoRepositorio;
import br.com.marcossousa.sac.repositorio.FiltroChamados;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/indicadores")
@Validated
@Tag(name = "Indicadores", description = "Tempo de resolução, SLA, CSAT e reabertura")
public class IndicadoresController {

    private final ChamadoRepositorio repositorio;

    public IndicadoresController(ChamadoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    @Operation(summary = "Indicadores gerais, com os mesmos filtros da lista de chamados")
    public Resumo gerais(
            @RequestParam(defaultValue = "24") @Positive double sla,
            @RequestParam(required = false) String mes,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String canal,
            @RequestParam(required = false) String agente) {
        var filtro = new FiltroChamados(mes, categoria, canal, agente, null);
        return Indicadores.resumo(repositorio.buscar(filtro), sla);
    }

    @GetMapping("/por/{dimensao}")
    @Operation(summary = "Indicadores agrupados por categoria, canal, agente ou mes")
    public List<LinhaGrupo> porDimensao(
            @PathVariable String dimensao,
            @RequestParam(defaultValue = "24") @Positive double sla) {
        return Indicadores.porGrupo(repositorio.buscar(FiltroChamados.TODOS), Dimensao.de(dimensao), sla);
    }

    @GetMapping("/ofensores")
    @Operation(summary = "Categorias com menos da metade dos chamados resolvidos no SLA")
    public List<LinhaGrupo> ofensores(@RequestParam(defaultValue = "24") @Positive double sla) {
        return Indicadores.ofensores(repositorio.buscar(FiltroChamados.TODOS), sla);
    }
}
