package br.edu.csa.model;

import br.edu.csa.exception.AutorizacaoLgpdException;
import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO ResponsavelLegal conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class ResponsavelLegal {
    private String id;
    private String nome;
    private String email;
    private String telefone;
    private String grauParentesco;
    private String alunoNome;

    public ResponsavelLegal(String id, String nome, String email, String telefone, String grauParentesco, String alunoNome) {
        this.id = id != null ? id : "";
        setNome(nome);
        setEmail(email);
        this.telefone = telefone != null ? telefone : "";
        this.grauParentesco = grauParentesco != null ? grauParentesco : "";
        this.alunoNome = alunoNome != null ? alunoNome : "";
    }

    public boolean autorizarCriacaoPerfil(Aluno aluno) {
        return aluno != null && aluno.isTermoLgpd();
    }

    /**
     * Valida formalmente a autorização LGPD do responsável legal para criação do perfil do aluno.
     */
    public void validarAutorizacaoCriacaoPerfil(Aluno aluno) throws AutorizacaoLgpdException {
        if (aluno == null) {
            throw new DadosInvalidosException("aluno", "O aluno não pode ser nulo para validação de autorização.");
        }
        if (!autorizarCriacaoPerfil(aluno)) {
            throw new AutorizacaoLgpdException(
                "O responsável legal " + this.nome + " ainda não autorizou o termo LGPD para o aluno " + aluno.getNome() + "."
            );
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("nome", "O nome do responsável legal é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            this.email = "";
            return;
        }
        String limpo = email.trim();
        if (!limpo.contains("@")) {
            throw new DadosInvalidosException("email", "E-mail inválido para o responsável legal: " + limpo);
        }
        this.email = limpo;
    }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone != null ? telefone : ""; }

    public String getGrauParentesco() { return grauParentesco; }
    public void setGrauParentesco(String grauParentesco) { this.grauParentesco = grauParentesco != null ? grauParentesco : ""; }

    public String getAlunoNome() { return alunoNome; }
    public void setAlunoNome(String alunoNome) { this.alunoNome = alunoNome != null ? alunoNome : ""; }
}
