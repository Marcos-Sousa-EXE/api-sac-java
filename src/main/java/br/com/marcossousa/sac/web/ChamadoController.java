package br.com.marcossousa.sac.web;

import br.com.marcossousa.sac.dominio.Chamado;
import br.com.marcossousa.sac.repositorio.ChamadoRepositorio;
import br.com.marcossousa.sac.repositorio.FiltroChamados;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chamados")
@Validated
@Tag(name = "Chamados", description = "Consulta e abertura de chamados")
public class ChamadoController {

    private final ChamadoRepositorio repositorio;

    public ChamadoController(ChamadoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    @Operation(summary = "Lista chamados com filtros e paginação, do mais recente para o mais antigo")
    public Pagina<Chamado> listar(
            @RequestParam(required = false) String mes,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String canal,
            @RequestParam(required = false) String agente,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho) {

        var filtro = new FiltroChamados(mes, categoria, canal, agente, status);
        var encontrados = repositorio.buscar(filtro).stream()
                .sorted(Comparator.comparing(Chamado::dataAbertura).reversed())
                .toList();
        return Pagina.de(encontrados, pagina, tamanho);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um chamado pelo número")
    public Chamado buscar(@PathVariable int id) {
        return repositorio.porId(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }

    @PostMapping
    @Operation(summary = "Abre um chamado novo (fica em memória enquanto a API estiver rodando)")
    public ResponseEntity<Chamado> criar(@Valid @RequestBody NovoChamadoRequest pedido) {
        var status = pedido.tempoResolucaoHoras() == null ? Chamado.EM_ANDAMENTO : Chamado.RESOLVIDO;
        var novo = repositorio.adicionar(new Chamado(
                0,
                LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES),
                pedido.canal().trim(),
                pedido.categoria().trim(),
                pedido.agente().trim(),
                status,
                pedido.tempoResolucaoHoras(),
                pedido.nota()));
        return ResponseEntity.created(URI.create("/api/chamados/" + novo.id())).body(novo);
    }
}
