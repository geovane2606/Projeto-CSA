package br.edu.csa.model;

import br.edu.csa.exception.AutenticacaoException;
import br.edu.csa.exception.AutorizacaoLgpdException;
import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe Aluno que herda de Usuario (Herança, Polimorfismo e Tratamento de Exceções POO).
 */
public class Aluno extends Usuario {
    private String status;
    private String perfil;
    private boolean termoLgpd;
    private String pranchaAtiva;
    private String tamanhoCartao;
    private boolean modoVoz;
    private int interacoesHoje;
    private String historico;

    public Aluno(String id, String nome, String email, String senha, String turma,
                 String status, String perfil, boolean termoLgpd,
                 String pranchaAtiva, String tamanhoCartao, boolean modoVoz,
                 int interacoesHoje, String historico) {
        super(id, nome, email, senha, turma);
        this.status = (status != null && !status.isBlank()) ? status : "Ativo";
        this.perfil = perfil != null ? perfil : "";
        this.termoLgpd = termoLgpd;
        this.pranchaAtiva = pranchaAtiva != null ? pranchaAtiva : "";
        this.tamanhoCartao = (tamanhoCartao == null || tamanhoCartao.isBlank()) ? "Médio" : tamanhoCartao;
        this.modoVoz = modoVoz;
        setInteracoesHoje(interacoesHoje);
        this.historico = historico != null ? historico : "";
    }

    @Override
    public String getRole() {
        return "aluno";
    }

    @Override
    public String getHomeScreen() {
        return "prancha";
    }

    @Override
    public void validarAutenticacao(String senhaInformada) throws AutenticacaoException {
        if ("Inativo".equalsIgnoreCase(this.status)) {
            throw new AutenticacaoException("O perfil do aluno " + getNome() + " está inativo.");
        }
        super.validarAutenticacao(senhaInformada);
    }

    /**
     * Garante que o aluno possui termo LGPD aceito antes de acessar recursos restritos.
     */
    public void validarAcessoLgpd() throws AutorizacaoLgpdException {
        if (!this.termoLgpd) {
            throw new AutorizacaoLgpdException(
                "Aceite do Termo de Uso / LGPD pendente para o aluno: " + getNome()
            );
        }
    }

    public void registrarInteracao(String rotuloPictograma, String categoria, String prancha, String horario) {
        if (rotuloPictograma == null || rotuloPictograma.isBlank()) {
            throw new DadosInvalidosException("rotuloPictograma", "O rótulo do pictograma é obrigatório para registrar interação.");
        }
        String catSegura = (categoria != null && !categoria.isBlank()) ? categoria : "Geral";
        String pranchaSegura = (prancha != null && !prancha.isBlank()) ? prancha : "Padrão";
        String horarioSeguro = (horario != null && !horario.isBlank()) ? horario : "--:--";

        this.interacoesHoje++;
        String novoItem = horarioSeguro + "|" + rotuloPictograma.trim() + "|" + catSegura + "|" + pranchaSegura;
        if (this.historico == null || this.historico.isBlank()) {
            this.historico = novoItem;
        } else {
            this.historico = novoItem + ";" + this.historico;
        }
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new DadosInvalidosException("status", "O status do aluno não pode estar vazio.");
        }
        this.status = status.trim();
    }

    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil != null ? perfil : ""; }

    public boolean isTermoLgpd() { return termoLgpd; }
    public void setTermoLgpd(boolean termoLgpd) { this.termoLgpd = termoLgpd; }

    public String getPranchaAtiva() { return pranchaAtiva; }
    public void setPranchaAtiva(String pranchaAtiva) { this.pranchaAtiva = pranchaAtiva != null ? pranchaAtiva : ""; }

    public String getTamanhoCartao() { return tamanhoCartao; }
    public void setTamanhoCartao(String tamanhoCartao) {
        if (tamanhoCartao == null || tamanhoCartao.isBlank()) {
            throw new DadosInvalidosException("tamanhoCartao", "O tamanho do cartão é obrigatório.");
        }
        this.tamanhoCartao = tamanhoCartao.trim();
    }

    public boolean isModoVoz() { return modoVoz; }
    public void setModoVoz(boolean modoVoz) { this.modoVoz = modoVoz; }

    public int getInteracoesHoje() { return interacoesHoje; }
    public void setInteracoesHoje(int interacoesHoje) {
        if (interacoesHoje < 0) {
            throw new DadosInvalidosException("interacoesHoje", "A quantidade de interações não pode ser negativa.");
        }
        this.interacoesHoje = interacoesHoje;
    }

    public String getHistorico() { return historico; }
    public void setHistorico(String historico) { this.historico = historico != null ? historico : ""; }
}
