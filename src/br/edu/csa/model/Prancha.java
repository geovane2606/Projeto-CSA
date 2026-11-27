package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;
import br.edu.csa.exception.EntidadeNaoEncontradaException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Classe POO que representa uma Prancha conforme Figura 1 — Diagrama de Classes de Projeto.
 * Suporta isolamento por professor (professorEmail) e vínculo de múltiplos alunos.
 */
public class Prancha {
    private String id;
    private String nome;
    private String professorEmail;
    private String professorNome;
    private String turma;
    private List<String> alunosVinculados;
    private List<String> pictogramaIds;
    private String layout;
    private boolean ativa;
    private String dataCriacao;
    private List<ItemPrancha> itens;
    private List<Arquivo> arquivos;

    public Prancha(String id, String nome, String professorEmail, String professorNome,
                   String turma, List<String> alunosVinculados, List<String> pictogramaIds,
                   String layout, boolean ativa, String dataCriacao) {
        this.id = id != null ? id : "";
        setNome(nome);
        this.professorEmail = professorEmail != null ? professorEmail : "";
        this.professorNome = professorNome != null ? professorNome : "";
        this.turma = (turma != null && !turma.isBlank()) ? turma : "3A";
        this.alunosVinculados = alunosVinculados != null ? new ArrayList<>(alunosVinculados) : new ArrayList<>();
        this.pictogramaIds = pictogramaIds != null ? new ArrayList<>(pictogramaIds) : new ArrayList<>();
        this.layout = (layout != null && !layout.isBlank()) ? layout : "4x3";
        this.ativa = ativa;
        this.dataCriacao = (dataCriacao != null && !dataCriacao.isBlank()) ? dataCriacao : "2026-10-31";
        this.itens = new ArrayList<>();
        this.arquivos = new ArrayList<>();
    }

    public static List<String> parseDelimitedList(String raw) {
        if (raw == null || raw.isBlank()) return new ArrayList<>();
        return Arrays.stream(raw.split("[;,]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !"Nenhum".equalsIgnoreCase(s) && !"Nenhuma".equalsIgnoreCase(s))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public String getAlunosVinculadosStr() {
        return String.join(";", alunosVinculados);
    }

    public String getPictogramaIdsStr() {
        return String.join(";", pictogramaIds);
    }

    public void adicionarPictograma(Pictograma pictograma) {
        if (pictograma == null) {
            throw new DadosInvalidosException("pictograma", "Não é possível adicionar um pictograma nulo à prancha.");
        }
        if (!pictogramaIds.contains(pictograma.getId())) {
            pictogramaIds.add(pictograma.getId());
            itens.add(new ItemPrancha("", this.nome, pictograma.getId(), pictograma.getRotulo(), itens.size() + 1, 1, itens.size() + 1));
        }
    }

    public void removerPictograma(Pictograma pictograma) {
        if (pictograma == null) {
            throw new DadosInvalidosException("pictograma", "Não é possível remover um pictograma nulo da prancha.");
        }
        pictogramaIds.remove(pictograma.getId());
        pictogramaIds.remove(pictograma.getRotulo());
        itens.removeIf(item -> item.getPictogramaId().equals(pictograma.getId())
                || item.getPictogramaRotulo().equalsIgnoreCase(pictograma.getRotulo()));
    }

    /**
     * Remove um pictograma exigindo que ele esteja vinculado à prancha,
     * lançando exceção verificada caso não seja encontrado.
     */
    public void removerPictogramaObrigatorio(Pictograma pictograma) throws EntidadeNaoEncontradaException {
        if (pictograma == null) {
            throw new DadosInvalidosException("pictograma", "O pictograma informado não pode ser nulo.");
        }
        boolean removido = pictogramaIds.remove(pictograma.getId()) | pictogramaIds.remove(pictograma.getRotulo());
        itens.removeIf(item -> item.getPictogramaId().equals(pictograma.getId())
                || item.getPictogramaRotulo().equalsIgnoreCase(pictograma.getRotulo()));
        if (!removido) {
            throw new EntidadeNaoEncontradaException("Pictograma na prancha " + this.nome, pictograma.getRotulo());
        }
    }

    public Prancha duplicarPrancha() {
        return new Prancha("", this.nome + " (Cópia)", this.professorEmail, this.professorNome,
                this.turma, new ArrayList<>(this.alunosVinculados), new ArrayList<>(this.pictogramaIds),
                this.layout, this.ativa, this.dataCriacao);
    }

    public void ativar() { this.ativa = true; }
    public void desativar() { this.ativa = false; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("nome", "O nome da prancha é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getProfessorEmail() { return professorEmail; }
    public void setProfessorEmail(String professorEmail) { this.professorEmail = professorEmail != null ? professorEmail : ""; }

    public String getProfessorNome() { return professorNome; }
    public void setProfessorNome(String professorNome) { this.professorNome = professorNome != null ? professorNome : ""; }

    public String getTurma() { return turma; }
    public void setTurma(String turma) { this.turma = turma != null ? turma : ""; }

    public List<String> getAlunosVinculados() { return alunosVinculados; }
    public void setAlunosVinculados(List<String> alunosVinculados) {
        this.alunosVinculados = alunosVinculados != null ? new ArrayList<>(alunosVinculados) : new ArrayList<>();
    }

    public List<String> getPictogramaIds() { return pictogramaIds; }
    public void setPictogramaIds(List<String> pictogramaIds) {
        this.pictogramaIds = pictogramaIds != null ? new ArrayList<>(pictogramaIds) : new ArrayList<>();
    }

    public String getLayout() { return layout; }
    public void setLayout(String layout) { this.layout = layout != null ? layout : "4x3"; }

    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    public String getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(String dataCriacao) { this.dataCriacao = dataCriacao != null ? dataCriacao : ""; }

    public List<ItemPrancha> getItens() { return itens; }
    public void setItens(List<ItemPrancha> itens) { this.itens = itens != null ? itens : new ArrayList<>(); }

    public List<Arquivo> getArquivos() { return arquivos; }
    public void setArquivos(List<Arquivo> arquivos) { this.arquivos = arquivos != null ? arquivos : new ArrayList<>(); }
}
