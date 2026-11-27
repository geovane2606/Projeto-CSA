package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO que representa um Pictograma conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class Pictograma {
    private String id;
    private String rotulo;
    private String imagemUrl;
    private String textoDescritivo;
    private boolean personalizado;
    private String categoria;
    private String audioUrl;
    private String textoAudio;
    private String prancha;
    private String pranchas;
    private String alunosVinculados;
    private boolean ativa;
    private int ordem;
    private int usos;
    private String ultimoUso;

    public Pictograma(String id, String rotulo, String imagemUrl, String textoDescritivo,
                      boolean personalizado, String categoria, String audioUrl, String textoAudio,
                      String prancha, String pranchas, String alunosVinculados,
                      boolean ativa, int ordem, int usos, String ultimoUso) {
        this.id = id != null ? id : "";
        setRotulo(rotulo);
        this.imagemUrl = imagemUrl != null ? imagemUrl : "";
        this.textoDescritivo = (textoDescritivo != null && !textoDescritivo.isBlank()) ? textoDescritivo : this.rotulo;
        this.personalizado = personalizado;
        this.categoria = (categoria != null && !categoria.isBlank()) ? categoria : "Geral";
        this.audioUrl = audioUrl != null ? audioUrl : "";
        this.textoAudio = (textoAudio != null && !textoAudio.isBlank()) ? textoAudio : this.rotulo;
        this.prancha = prancha != null ? prancha : "";
        this.pranchas = (pranchas != null && !pranchas.isBlank()) ? pranchas : this.prancha;
        this.alunosVinculados = alunosVinculados != null ? alunosVinculados : "";
        this.ativa = ativa;
        setOrdem(ordem);
        setUsos(usos);
        this.ultimoUso = ultimoUso != null ? ultimoUso : "";
    }

    public void incrementarUso(String nomeAluno, String horario) {
        if (nomeAluno == null || nomeAluno.isBlank()) {
            throw new DadosInvalidosException("nomeAluno", "O nome do aluno é obrigatório para registrar uso do pictograma.");
        }
        String horarioSeguro = (horario != null && !horario.isBlank()) ? horario : "--:--";
        this.usos++;
        this.ultimoUso = horarioSeguro + " - " + nomeAluno.trim();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getRotulo() { return rotulo; }
    public void setRotulo(String rotulo) {
        if (rotulo == null || rotulo.isBlank()) {
            throw new DadosInvalidosException("rotulo", "O rótulo do pictograma é obrigatório.");
        }
        this.rotulo = rotulo.trim();
    }

    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl != null ? imagemUrl : ""; }

    public String getTextoDescritivo() { return textoDescritivo; }
    public void setTextoDescritivo(String textoDescritivo) { this.textoDescritivo = textoDescritivo != null ? textoDescritivo : ""; }

    public boolean isPersonalizado() { return personalizado; }
    public void setPersonalizado(boolean personalizado) { this.personalizado = personalizado; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new DadosInvalidosException("categoria", "A categoria do pictograma é obrigatória.");
        }
        this.categoria = categoria.trim();
    }

    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl != null ? audioUrl : ""; }

    public String getTextoAudio() { return textoAudio; }
    public void setTextoAudio(String textoAudio) { this.textoAudio = textoAudio != null ? textoAudio : ""; }

    public String getPrancha() { return prancha; }
    public void setPrancha(String prancha) { this.prancha = prancha != null ? prancha : ""; }

    public String getPranchas() { return pranchas; }
    public void setPranchas(String pranchas) { this.pranchas = pranchas != null ? pranchas : ""; }

    public String getAlunosVinculados() { return alunosVinculados; }
    public void setAlunosVinculados(String alunosVinculados) { this.alunosVinculados = alunosVinculados != null ? alunosVinculados : ""; }

    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) {
        if (ordem < 0) {
            throw new DadosInvalidosException("ordem", "A ordem do pictograma não pode ser negativa.");
        }
        this.ordem = ordem;
    }

    public int getUsos() { return usos; }
    public void setUsos(int usos) {
        if (usos < 0) {
            throw new DadosInvalidosException("usos", "A contagem de usos do pictograma não pode ser negativa.");
        }
        this.usos = usos;
    }

    public String getUltimoUso() { return ultimoUso; }
    public void setUltimoUso(String ultimoUso) { this.ultimoUso = ultimoUso != null ? ultimoUso : ""; }
}
