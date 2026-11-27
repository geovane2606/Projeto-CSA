package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

/**
 * Enumeração StatusUsuario conforme Figura 1 — Diagrama de Classes de Projeto.
 */
public enum StatusUsuario {
    ATIVO,
    INATIVO;

    /**
     * Converte texto para StatusUsuario com tratamento de exceção personalizada.
     */
    public static StatusUsuario fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new DadosInvalidosException("status", "O status do usuário não pode estar vazio.");
        }
        try {
            return StatusUsuario.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException("status", "Status de usuário inválido: " + valor + ". Use ATIVO ou INATIVO.", e);
        }
    }
}
