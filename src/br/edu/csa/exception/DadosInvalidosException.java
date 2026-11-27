package br.edu.csa.exception;

/**
 * Exceção não verificada (unchecked) lançada quando um dado viola
 * uma invariante ou regra de validação das classes de modelo (POO).
 */
public class DadosInvalidosException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String campo;
    private final String codigoErro;

    public DadosInvalidosException(String mensagem) {
        this("", mensagem);
    }

    public DadosInvalidosException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo != null ? campo : "";
        this.codigoErro = "CSA_DADOS_INVALIDOS";
    }

    public DadosInvalidosException(String campo, String mensagem, Throwable causa) {
        super(mensagem, causa);
        this.campo = campo != null ? campo : "";
        this.codigoErro = "CSA_DADOS_INVALIDOS";
    }

    public String getCampo() {
        return campo;
    }

    public String getCodigoErro() {
        return codigoErro;
    }
}
