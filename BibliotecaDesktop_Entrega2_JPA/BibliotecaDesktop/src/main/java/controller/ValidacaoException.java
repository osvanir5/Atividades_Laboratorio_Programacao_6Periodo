package controller;

/** Lançada quando os dados informados na tela não passam na validação. */
public class ValidacaoException extends Exception {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
