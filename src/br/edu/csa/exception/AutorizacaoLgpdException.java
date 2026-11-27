package br.edu.csa.exception;

/**
 * Exceção verificada (checked) lançada quando o aceite LGPD/Termos de Uso
 * obrigatório não foi concedido para o perfil do aluno.
 */
public class AutorizacaoLgpdException extends CsaException {
    private static final long serialVersionUID = 1L;

    public AutorizacaoLgpdException(String mensagem) {
        super("CSA_LGPD_PENDENTE", mensagem);
    }
}
