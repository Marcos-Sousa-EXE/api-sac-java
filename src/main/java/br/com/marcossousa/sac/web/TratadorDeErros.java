package br.com.marcossousa.sac.web;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Respostas de erro no padrão Problem Details (RFC 9457), com mensagens em português. */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(ChamadoNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(ChamadoNaoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, "Chamado não encontrado", e.getMessage(), List.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail argumentoInvalido(IllegalArgumentException e) {
        return problema(HttpStatus.BAD_REQUEST, "Parâmetro inválido", e.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail corpoInvalido(MethodArgumentNotValidException e) {
        var erros = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .sorted()
                .toList();
        return problema(HttpStatus.BAD_REQUEST, "Dados inválidos", "Corrija os campos indicados.", erros);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpoIlegivel(HttpMessageNotReadableException e) {
        return problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "O corpo da requisição não é um JSON válido ou tem um campo com o tipo errado.", List.of());
    }

    @ExceptionHandler({HandlerMethodValidationException.class, ConstraintViolationException.class,
            MethodArgumentTypeMismatchException.class})
    public ProblemDetail parametroInvalido(Exception e) {
        return problema(HttpStatus.BAD_REQUEST, "Parâmetro inválido", "Confira os parâmetros da consulta.", List.of());
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe, List<String> erros) {
        var p = ProblemDetail.forStatusAndDetail(status, detalhe);
        p.setTitle(titulo);
        if (!erros.isEmpty()) {
            p.setProperty("erros", erros);
        }
        return p;
    }
}
