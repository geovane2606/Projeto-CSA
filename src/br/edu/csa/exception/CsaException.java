package br.edu.csa.exception;

/**
 * Exceção verificada (checked) base do domínio do Projeto CSA.
 * Demonstra herança e encapsulamento no tratamento de exceções em POO.
 */
public class CsaException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String codigoErro;

    public CsaException(String mensagem) {
        this("CSA_ERRO", mensagem);
    }

    public CsaException(String codigoErro, String mensagem) {
        super(mensagem);
        this.codigoErro = (codigoErro != null && !codigoErro.isBlank()) ? codigoErro : "CSA_ERRO";
    }

    public CsaException(String mensagem, Throwable causa) {
        this("CSA_ERRO", mensagem, causa);
    }

    public CsaException(String codigoErro, String mensagem, Throwable causa) {
        super(mensagem, causa);
        this.codigoErro = (codigoErro != null && !codigoErro.isBlank()) ? codigoErro : "CSA_ERRO";
    }

    public String getCodigoErro() {
        return codigoErro;
    }
}
