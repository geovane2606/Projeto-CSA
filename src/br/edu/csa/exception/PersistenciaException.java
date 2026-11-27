package br.edu.csa.exception;

/**
 * Exceção verificada (checked) lançada em erros de acesso a banco de dados,
 * arquivos ou serviços externos de persistência.
 */
public class PersistenciaException extends CsaException {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem) {
        super("CSA_PERSISTENCIA", mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super("CSA_PERSISTENCIA", mensagem, causa);
    }
}
