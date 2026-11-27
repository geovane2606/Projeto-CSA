package br.edu.csa.exception;

/**
 * Exceção verificada (checked) lançada em falhas de autenticação ou permissão de usuários.
 */
public class AutenticacaoException extends CsaException {
    private static final long serialVersionUID = 1L;

    public AutenticacaoException(String mensagem) {
        super("CSA_AUTH_FALHA", mensagem);
    }

    public AutenticacaoException(String mensagem, Throwable causa) {
        super("CSA_AUTH_FALHA", mensagem, causa);
    }
}
