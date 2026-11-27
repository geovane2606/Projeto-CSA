package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO ItemPrancha conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class ItemPrancha {
    private String id;
    private String prancha;
    private String pictogramaId;
    private String pictogramaRotulo;
    private int posicaoGrade;
    private int tamanho;
    private int ordem;

    public ItemPrancha(String id, String prancha, String pictogramaId, String pictogramaRotulo,
                       int posicaoGrade, int tamanho, int ordem) {
        this.id = id != null ? id : "";
        this.prancha = prancha != null ? prancha : "";
        this.pictogramaId = pictogramaId != null ? pictogramaId : "";
        this.pictogramaRotulo = pictogramaRotulo != null ? pictogramaRotulo : "";
        setPosicaoGrade(posicaoGrade);
        setTamanho(tamanho);
        setOrdem(ordem);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getPrancha() { return prancha; }
    public void setPrancha(String prancha) { this.prancha = prancha != null ? prancha : ""; }

    public String getPictogramaId() { return pictogramaId; }
    public void setPictogramaId(String pictogramaId) { this.pictogramaId = pictogramaId != null ? pictogramaId : ""; }

    public String getPictogramaRotulo() { return pictogramaRotulo; }
    public void setPictogramaRotulo(String pictogramaRotulo) { this.pictogramaRotulo = pictogramaRotulo != null ? pictogramaRotulo : ""; }

    public int getPosicaoGrade() { return posicaoGrade; }
    public void setPosicaoGrade(int posicaoGrade) {
        if (posicaoGrade < 0) {
            throw new DadosInvalidosException("posicaoGrade", "A posição na grade não pode ser negativa.");
        }
        this.posicaoGrade = posicaoGrade;
    }

    public int getTamanho() { return tamanho; }
    public void setTamanho(int tamanho) {
        if (tamanho <= 0) {
            throw new DadosInvalidosException("tamanho", "O tamanho do item na prancha deve ser maior que zero.");
        }
        this.tamanho = tamanho;
    }

    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) {
        if (ordem < 0) {
            throw new DadosInvalidosException("ordem", "A ordem do item na prancha não pode ser negativa.");
        }
        this.ordem = ordem;
    }
}
