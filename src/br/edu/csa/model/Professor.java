package br.edu.csa.model;

import br.edu.csa.exception.AutenticacaoException;
import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe Professor que herda de Usuario (Herança, Polimorfismo e Tratamento de Exceções POO).
 */
public class Professor extends Usuario {
    private String pranchaAtiva;
    private String cargo;

    public Professor(String id, String nome, String email, String senha, String turma,
                     String pranchaAtiva, String cargo) {
        super(id, nome, email, senha, turma);
        this.pranchaAtiva = pranchaAtiva != null ? pranchaAtiva : "";
        this.cargo = cargo != null ? cargo : "";
    }

    @Override
    public String getRole() {
        return "professor";
    }

    @Override
    public String getHomeScreen() {
        return "painel";
    }

    /**
     * Valida se o professor possui e-mail institucional cadastrado para gerenciar pranchas.
     */
    public void validarPermissaoGestao() throws AutenticacaoException {
        if (getEmail() == null || getEmail().isBlank()) {
            throw new AutenticacaoException("Professor sem e-mail institucional cadastrado não pode gerenciar pranchas.");
        }
    }

    public String getPranchaAtiva() { return pranchaAtiva; }
    public void setPranchaAtiva(String pranchaAtiva) {
        this.pranchaAtiva = pranchaAtiva != null ? pranchaAtiva.trim() : "";
    }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) {
        if (cargo == null || cargo.isBlank()) {
            throw new DadosInvalidosException("cargo", "O cargo do professor não pode estar vazio.");
        }
        this.cargo = cargo.trim();
    }
}
