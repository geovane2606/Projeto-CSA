package br.edu.csa.model;

import br.edu.csa.exception.AutorizacaoLgpdException;
import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO TermosDeUso conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class TermosDeUso {
    private String id;
    private String versao;
    private String dataAceite;
    private boolean aceito;
    private String responsavelNome;
    private String alunoNome;

    public TermosDeUso(String id, String versao, String dataAceite, boolean aceito, String responsavelNome, String alunoNome) {
        this.id = id != null ? id : "";
        this.versao = (versao != null && !versao.isBlank()) ? versao.trim() : "1.0 - LGPD";
        this.dataAceite = dataAceite != null ? dataAceite : "";
        this.aceito = aceito;
        this.responsavelNome = responsavelNome != null ? responsavelNome : "";
        this.alunoNome = alunoNome != null ? alunoNome : "";
    }

    public void aceitar(Usuario usuario) {
        if (usuario == null) {
            throw new DadosInvalidosException("usuario", "É obrigatório informar o usuário para registrar o aceite dos termos.");
        }
        this.aceito = true;
    }

    public boolean verificarAceite(Usuario usuario) {
        return usuario != null && this.aceito;
    }

    /**
     * Garante que o termo de uso foi aceito, lançando exceção verificada caso contrário.
     */
    public void validarAceite(Usuario usuario) throws AutorizacaoLgpdException {
        if (usuario == null) {
            throw new DadosInvalidosException("usuario", "O usuário não pode ser nulo na validação do termo de uso.");
        }
        if (!this.aceito) {
            throw new AutorizacaoLgpdException(
                "Termo de Uso (" + this.versao + ") ainda não aceito para o usuário " + usuario.getNome() + "."
            );
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getVersao() { return versao; }
    public void setVersao(String versao) {
        if (versao == null || versao.isBlank()) {
            throw new DadosInvalidosException("versao", "A versão do termo de uso é obrigatória.");
        }
        this.versao = versao.trim();
    }

    public String getDataAceite() { return dataAceite; }
    public void setDataAceite(String dataAceite) { this.dataAceite = dataAceite != null ? dataAceite : ""; }

    public boolean isAceito() { return aceito; }
    public void setAceito(boolean aceito) { this.aceito = aceito; }

    public String getResponsavelNome() { return responsavelNome; }
    public void setResponsavelNome(String responsavelNome) { this.responsavelNome = responsavelNome != null ? responsavelNome : ""; }

    public String getAlunoNome() { return alunoNome; }
    public void setAlunoNome(String alunoNome) { this.alunoNome = alunoNome != null ? alunoNome : ""; }
}
