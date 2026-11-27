package br.edu.csa.model;

import br.edu.csa.exception.DadosInvalidosException;

/**
 * Classe POO que representa uma Instituição de Ensino vinculada ao Projeto CSA.
 * Mapeada manualmente via JDBC puro (sem @Entity), conforme especificação da Unidade 3.
 */
public class Instituicao {
    private long cnpj;
    private String nomeInstituicao;
    private String municipio;

    public Instituicao(long cnpj, String nomeInstituicao, String municipio) {
        setCnpj(cnpj);
        setNomeInstituicao(nomeInstituicao);
        setMunicipio(municipio);
    }

    public long getCnpj() {
        return cnpj;
    }

    public void setCnpj(long cnpj) {
        if (cnpj <= 0) {
            throw new DadosInvalidosException("cnpj", "O CNPJ da instituição deve ser um número positivo.");
        }
        this.cnpj = cnpj;
    }

    public String getNomeInstituicao() {
        return nomeInstituicao;
    }

    public void setNomeInstituicao(String nomeInstituicao) {
        if (nomeInstituicao == null || nomeInstituicao.isBlank()) {
            throw new DadosInvalidosException("nomeInstituicao", "O nome da instituição é obrigatório.");
        }
        this.nomeInstituicao = nomeInstituicao.trim();
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        if (municipio == null || municipio.isBlank()) {
            throw new DadosInvalidosException("municipio", "O município da instituição é obrigatório.");
        }
        this.municipio = municipio.trim();
    }

    @Override
    public String toString() {
        return nomeInstituicao + " (" + municipio + " - CNPJ: " + cnpj + ")";
    }
}
