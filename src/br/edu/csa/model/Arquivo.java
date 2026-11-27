package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO Arquivo conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class Arquivo {
    private String id;
    private String nome;
    private String tipo;
    private String url;
    private String dataCriacao;
    private String prancha;

    public Arquivo(String id, String nome, String tipo, String url, String dataCriacao, String prancha) {
        this.id = id != null ? id : "";
        setNome(nome);
        this.tipo = (tipo != null && !tipo.isBlank()) ? tipo.trim() : "PDF";
        this.url = url != null ? url : "";
        this.dataCriacao = dataCriacao != null ? dataCriacao : "";
        this.prancha = prancha != null ? prancha : "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("nome", "O nome do arquivo é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new DadosInvalidosException("tipo", "O tipo do arquivo não pode estar vazio.");
        }
        this.tipo = tipo.trim();
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url != null ? url : ""; }

    public String getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(String dataCriacao) { this.dataCriacao = dataCriacao != null ? dataCriacao : ""; }

    public String getPrancha() { return prancha; }
    public void setPrancha(String prancha) { this.prancha = prancha != null ? prancha : ""; }
}
