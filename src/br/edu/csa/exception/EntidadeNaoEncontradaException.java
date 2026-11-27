package br.edu.csa.exception;

/**
 * Exceção verificada (checked) lançada quando uma entidade ou recurso solicitado
 * não é localizado no modelo ou na camada de persistência.
 */
public class EntidadeNaoEncontradaException extends CsaException {
    private static final long serialVersionUID = 1L;

    private final String entidade;
    private final String identificador;

    public EntidadeNaoEncontradaException(String entidade, String identificador) {
        super("CSA_NAO_ENCONTRADO", entidade + " não encontrado(a) para o identificador: " + identificador);
        this.entidade = entidade != null ? entidade : "";
        this.identificador = identificador != null ? identificador : "";
    }

    public String getEntidade() {
        return entidade;
    }

    public String getIdentificador() {
        return identificador;
    }
}
