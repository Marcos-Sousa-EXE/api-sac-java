package br.com.marcossousa.sac.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Dados para abrir um chamado. Sem tempo de resolução, o chamado entra como "Em andamento".
 */
public record NovoChamadoRequest(
        @NotBlank(message = "informe o canal") @Size(max = 40) String canal,
        @NotBlank(message = "informe a categoria") @Size(max = 60) String categoria,
        @NotBlank(message = "informe o agente") @Size(max = 60) String agente,
        @PositiveOrZero(message = "o tempo de resolução não pode ser negativo") Double tempoResolucaoHoras,
        @Min(value = 1, message = "a nota vai de 1 a 5") @Max(value = 5, message = "a nota vai de 1 a 5") Integer nota) {
}
