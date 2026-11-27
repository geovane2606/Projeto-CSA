package br.edu.csa.model;

import br.edu.csa.exception.AutenticacaoException;
import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe abstrata base representando qualquer usuário do sistema CSA.
 * Demonstra Abstração, Encapsulamento e Tratamento de Exceções (POO).
 */
public abstract class Usuario {
    private String id;
    private String nome;
    private String email;
    private String senha;
    private String turma;

    public Usuario(String id, String nome, String email, String senha, String turma) {
        this.id = id != null ? id : "";
        setNome(nome);
        setEmail(email);
        this.senha = senha != null ? senha : "";
        this.turma = turma != null ? turma : "";
    }

    // Polimorfismo: cada subclasse define seu papel e tela inicial
    public abstract String getRole();
    public abstract String getHomeScreen();

    public String getIniciais() {
        if (nome == null || nome.isBlank()) return "?";
        try {
            String limpo = nome.replace("Prof.", "").trim();
            String[] partes = limpo.split("\\s+");
            if (partes.length == 0 || partes[0].isEmpty()) {
                return "?";
            }
            if (partes.length == 1) {
                return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
            }
            return ("" + partes[0].charAt(0) + partes[partes.length - 1].charAt(0)).toUpperCase();
        } catch (IndexOutOfBoundsException e) {
            return "?";
        }
    }

    public boolean autenticar(String senhaInformada) {
        return this.senha != null && !this.senha.isBlank() && this.senha.equals(senhaInformada);
    }

    /**
     * Valida a autenticação do usuário lançando exceção verificada em caso de falha.
     */
    public void validarAutenticacao(String senhaInformada) throws AutenticacaoException {
        if (senhaInformada == null || senhaInformada.isBlank()) {
            throw new AutenticacaoException("A senha informada não pode estar vazia.");
        }
        if (!autenticar(senhaInformada)) {
            throw new AutenticacaoException("Credenciais inválidas para o usuário: " + this.nome);
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id != null ? id : ""; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("nome", "O nome do usuário é obrigatório.");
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
            throw new DadosInvalidosException("email", "E-mail inválido para o usuário: " + limpo);
        }
        this.email = limpo;
    }

    public String getSenha() { return senha; }
    public void setSenha(String senha) {
        if (senha == null || senha.isBlank()) {
            throw new DadosInvalidosException("senha", "A senha do usuário não pode estar vazia.");
        }
        this.senha = senha;
    }

    public String getTurma() { return turma; }
    public void setTurma(String turma) { this.turma = turma != null ? turma.trim() : ""; }
}
