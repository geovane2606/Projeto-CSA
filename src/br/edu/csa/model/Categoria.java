package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO Categoria conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class Categoria {
    private String id;
    private String nome;
    private String descricao;
    private String icone;

    public Categoria(String id, String nome, String descricao, String icone) {
        this.id = id != null ? id : "";
        setNome(nome);
        this.descricao = descricao != null ? descricao : "";
        this.icone = (icone != null && !icone.isBlank()) ? icone : "ti-photo";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("nome", "O nome da categoria é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao != null ? descricao : ""; }

    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = (icone != null && !icone.isBlank()) ? icone.trim() : "ti-photo"; }
}
