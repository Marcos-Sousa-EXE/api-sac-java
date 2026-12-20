# API de Chamados de SAC em Java

![Testes](https://github.com/Marcos-Sousa-EXE/api-sac-java/actions/workflows/testes.yml/badge.svg)

**▶️ Experimente sem instalar nada: https://marcos-sousa-exe.github.io/api-sac-java/**
*(demonstração que roda no navegador, com os mesmos dados e regras da API)*

API REST em **Java 21 + Spring Boot 3** para consultar seis meses de chamados de **SAC / pós-venda de varejo**, abrir chamados novos e calcular os indicadores que uma liderança de atendimento acompanha: tempo médio de resolução, % dentro do SLA, CSAT e reabertura.

É a mesma base de 1.368 chamados dos projetos [analise-sac-varejo](https://github.com/Marcos-Sousa-EXE/analise-sac-varejo) (Python), [analise-chamados-csharp](https://github.com/Marcos-Sousa-EXE/analise-chamados-csharp) (C#) e [dashboard-sac](https://github.com/Marcos-Sousa-EXE/dashboard-sac) (JavaScript). Os quatro chegam aos mesmos números, e os testes conferem isso.

## Endpoints

| Método | Caminho | O que faz |
|---|---|---|
| `GET` | `/api/chamados` | Lista chamados, do mais recente para o mais antigo. Filtros opcionais: `mes` (AAAA-MM), `categoria`, `canal`, `agente`, `status`. Paginação: `pagina` (começa em 0) e `tamanho` (1 a 100) |
| `GET` | `/api/chamados/{id}` | Busca um chamado pelo número |
| `POST` | `/api/chamados` | Abre um chamado novo, com validação dos campos |
| `GET` | `/api/indicadores` | Indicadores gerais, com os mesmos filtros da lista e o `sla` em horas (padrão 24) |
| `GET` | `/api/indicadores/por/{dimensao}` | Indicadores por `categoria`, `canal`, `agente` ou `mes` |
| `GET` | `/api/indicadores/ofensores` | Categorias com menos da metade dos chamados resolvidos no SLA |

**Documentação interativa (Swagger):** depois de subir a API no seu computador (veja [Como rodar](#como-rodar)), abra `localhost:8080/swagger-ui.html` no navegador para testar cada endpoint. Para experimentar sem instalar nada, use a [demonstração online](https://marcos-sousa-exe.github.io/api-sac-java/).

### Exemplos

```http
GET /api/indicadores
```

```json
{
  "chamados": 1368,
  "emAndamento": 33,
  "tempoMedioHoras": 17.9,
  "pctNoSla": 70.9,
  "pctRespondeuPesquisa": 78.9,
  "csat": 55.2,
  "notaMedia": 3.58,
  "pctReabertura": 5.0
}
```

*(valores arredondados aqui para leitura; a API devolve o número completo)*

```http
POST /api/chamados
Content-Type: application/json

{ "canal": "WhatsApp", "categoria": "Troca/Devolução", "agente": "Ana Silva" }
```

Resposta `201 Created`, com o cabeçalho `Location: /api/chamados/2369`. Sem tempo de resolução, o chamado entra como **Em andamento**.

Erros seguem o padrão **Problem Details (RFC 9457)**, com mensagens em português:

```json
{
  "status": 400,
  "title": "Dados inválidos",
  "detail": "Corrija os campos indicados.",
  "erros": ["canal: informe o canal", "nota: a nota vai de 1 a 5"]
}
```

## O que o projeto demonstra

- API REST com **Spring Boot**: controladores, injeção de dependência e respostas HTTP corretas (`200`, `201` com `Location`, `400`, `404`)
- **Bean Validation** (`@NotBlank`, `@Min`, `@Max`...) no corpo e nos parâmetros
- Tratamento centralizado de erros com `@RestControllerAdvice` e `ProblemDetail`
- Regras de negócio separadas do Spring, em Java puro (`dominio/`), com `record`, `enum` e **Streams**
- Paginação e filtros
- Documentação **OpenAPI / Swagger** gerada a partir do código
- **Testes com JUnit 5 e MockMvc**, rodando a cada envio pelo **GitHub Actions**

## Como rodar

Requer **Java 21** e **Maven**.

```bash
mvn spring-boot:run     # sobe a API em http://localhost:8080
mvn test                # roda os testes
```

Os chamados de exemplo são carregados de `src/main/resources/dados/chamados_pos_venda.csv` quando a API sobe. Os chamados abertos pelo `POST` ficam em memória enquanto a API estiver rodando.

## Estrutura

```
src/main/java/br/com/marcossousa/sac/
├── ApiSacApplication.java          # ponto de entrada
├── dominio/                        # regras de negócio, sem Spring
│   ├── Chamado.java
│   ├── LeitorCsv.java              # leitura e validação do CSV
│   └── Indicadores.java            # TMR, SLA, CSAT, reabertura, agrupamentos
├── repositorio/                    # chamados em memória e filtros
└── web/                            # controladores, validação e tratamento de erros
src/test/java/...                   # testes de unidade (domínio) e de API (MockMvc)
docs/                               # demonstração publicada no GitHub Pages
```

> Os dados e nomes deste repositório são fictícios e servem apenas para demonstração.

## Autor

Marcos André Sousa Cardoso — [LinkedIn](https://www.linkedin.com/in/marcsou777) · [GitHub](https://github.com/Marcos-Sousa-EXE)
