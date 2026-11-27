package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO Audio conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class Audio {
    private String id;
    private String url;
    private float duracao;
    private String texto;

    public Audio(String id, String url, float duracao, String texto) {
        this.id = id != null ? id : "";
        this.url = url != null ? url.trim() : "";
        setDuracao(duracao);
        this.texto = texto != null ? texto.trim() : "";
        if (this.url.isEmpty() && this.texto.isEmpty()) {
            throw new DadosInvalidosException("audio", "O áudio deve possuir uma URL ou um texto para síntese de voz.");
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url != null ? url.trim() : ""; }

    public float getDuracao() { return duracao; }
    public void setDuracao(float duracao) {
        if (duracao < 0) {
            throw new DadosInvalidosException("duracao", "A duração do áudio não pode ser negativa.");
        }
        this.duracao = duracao;
    }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto != null ? texto.trim() : ""; }
}
