package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe POO Interacao conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public class Interacao {
    private String id;
    private String dataHora;
    private int ordemNaSequencia;
    private String alunoId;
    private String alunoNome;
    private String prancha;
    private List<String> pictogramas;

    public Interacao(String id, String dataHora, int ordemNaSequencia,
                     String alunoId, String alunoNome, String prancha, List<String> pictogramas) {
        this.id = id != null ? id : "";
        this.dataHora = dataHora != null ? dataHora : "";
        setOrdemNaSequencia(ordemNaSequencia);
        this.alunoId = alunoId != null ? alunoId : "";
        this.alunoNome = alunoNome != null ? alunoNome : "";
        this.prancha = prancha != null ? prancha : "";
        this.pictogramas = pictogramas != null ? new ArrayList<>(pictogramas) : new ArrayList<>();
    }

    public static Interacao registrar(Aluno aluno, List<String> pictogramas, String prancha, String dataHora) {
        if (aluno == null) {
            throw new DadosInvalidosException("aluno", "O aluno é obrigatório para registrar uma interação.");
        }
        if (pictogramas == null || pictogramas.isEmpty()) {
            throw new DadosInvalidosException("pictogramas", "Informe ao menos um pictograma para registrar a interação.");
        }
        return new Interacao("", dataHora, 1, aluno.getId(), aluno.getNome(), prancha, pictogramas);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora != null ? dataHora : ""; }

    public int getOrdemNaSequencia() { return ordemNaSequencia; }
    public void setOrdemNaSequencia(int ordemNaSequencia) {
        if (ordemNaSequencia < 0) {
            throw new DadosInvalidosException("ordemNaSequencia", "A ordem na sequência não pode ser negativa.");
        }
        this.ordemNaSequencia = ordemNaSequencia;
    }

    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId != null ? alunoId : ""; }

    public String getAlunoNome() { return alunoNome; }
    public void setAlunoNome(String alunoNome) { this.alunoNome = alunoNome != null ? alunoNome : ""; }

    public String getPrancha() { return prancha; }
    public void setPrancha(String prancha) { this.prancha = prancha != null ? prancha : ""; }

    public List<String> getPictogramas() { return pictogramas; }
    public void setPictogramas(List<String> pictogramas) {
        if (pictogramas == null) {
            throw new DadosInvalidosException("pictogramas", "A lista de pictogramas não pode ser nula.");
        }
        this.pictogramas = new ArrayList<>(pictogramas);
    }
}
