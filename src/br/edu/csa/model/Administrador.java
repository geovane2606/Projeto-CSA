package br.edu.csa.model;

import br.edu.csa.exception.AutenticacaoException;
import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO Administrador (Professor) que herda de Professor/Usuario conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class Administrador extends Professor {
    private String funcao;
    private String instituicao;

    public Administrador(String id, String nome, String email, String senha, String turma,
                         String pranchaAtiva, String funcao, String instituicao) {
        super(id, nome, email, senha, turma, pranchaAtiva, funcao);
        this.funcao = funcao != null ? funcao : "";
        this.instituicao = (instituicao != null && !instituicao.isBlank()) ? instituicao.trim() : "Escola Municipal CSA";
    }

    /**
     * Valida se o administrador possui credenciais e função válidas para operações administrativas.
     */
    public void validarPermissaoAdministrativa() throws AutenticacaoException {
        validarPermissaoGestao();
        if (this.funcao == null || this.funcao.isBlank()) {
            throw new AutenticacaoException("Administrador sem função definida não pode executar ações administrativas.");
        }
    }

    public String getFuncao() { return funcao; }
    public void setFuncao(String funcao) {
        if (funcao == null || funcao.isBlank()) {
            throw new DadosInvalidosException("funcao", "A função do administrador é obrigatória.");
        }
        this.funcao = funcao.trim();
    }

    public String getInstituicao() { return instituicao; }
    public void setInstituicao(String instituicao) {
        if (instituicao == null || instituicao.isBlank()) {
            throw new DadosInvalidosException("instituicao", "A instituição do administrador é obrigatória.");
        }
        this.instituicao = instituicao.trim();
    }
}
