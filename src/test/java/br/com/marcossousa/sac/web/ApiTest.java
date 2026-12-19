package br.com.marcossousa.sac.web;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD) // cada teste começa com a base original
class ApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listaComFiltroEPaginacao() throws Exception {
        mvc.perform(get("/api/chamados").param("categoria", "Entrega atrasada").param("tamanho", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(5)))
                .andExpect(jsonPath("$.itens[0].categoria").value("Entrega atrasada"))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(5));
    }

    @Test
    void buscaUmChamadoPeloNumero() throws Exception {
        mvc.perform(get("/api/chamados/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1001))
                .andExpect(jsonPath("$.dataAbertura").value("2026-06-01T10:22:00"));
    }

    @Test
    void chamadoInexistenteDevolve404() throws Exception {
        mvc.perform(get("/api/chamados/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Chamado 9999 não encontrado."));
    }

    @Test
    void abreChamadoNovo() throws Exception {
        var corpo = """
                {"canal": "WhatsApp", "categoria": "Troca/Devolução", "agente": "Ana Silva"}
                """;
        mvc.perform(post("/api/chamados").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/chamados/")))
                .andExpect(jsonPath("$.id").value(2369))
                .andExpect(jsonPath("$.status").value("Em andamento"));
    }

    @Test
    void recusaChamadoComCamposInvalidos() throws Exception {
        var corpo = """
                {"canal": "", "categoria": "Elogio", "agente": "Ana Silva", "nota": 7}
                """;
        mvc.perform(post("/api/chamados").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros", hasItem("canal: informe o canal")))
                .andExpect(jsonPath("$.erros", hasItem("nota: a nota vai de 1 a 5")));
    }

    @Test
    void indicadoresGeraisBatemComOsOutrosProjetos() throws Exception {
        mvc.perform(get("/api/indicadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chamados").value(1368))
                .andExpect(jsonPath("$.pctNoSla", closeTo(70.9, 0.05)))
                .andExpect(jsonPath("$.csat", closeTo(55.2, 0.05)));
    }

    @Test
    void indicadoresPorMesEOfensores() throws Exception {
        mvc.perform(get("/api/indicadores/por/mes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[5].grupo").value("2026-11"));

        mvc.perform(get("/api/indicadores/ofensores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void dimensaoOuParametroInvalidoDevolve400() throws Exception {
        mvc.perform(get("/api/indicadores/por/cor")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/chamados").param("tamanho", "500")).andExpect(status().isBadRequest());
    }
}
