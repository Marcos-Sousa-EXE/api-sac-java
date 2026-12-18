package br.com.marcossousa.sac.web;

public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(int id) {
        super("Chamado " + id + " não encontrado.");
    }
}
