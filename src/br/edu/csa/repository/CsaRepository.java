package br.edu.csa.repository;

import br.edu.csa.model.Aluno;
import br.edu.csa.model.Pictograma;
import br.edu.csa.model.Prancha;
import br.edu.csa.model.Professor;
import java.util.List;

/**
 * Interface de Persistência (Padrão DAO / Repository em POO) alinhada ao Diagrama de Classes de Projeto.
 */
public interface CsaRepository {
    List<Aluno> listarAlunos() throws Exception;
    List<Professor> listarProfessores() throws Exception;
    List<Pictograma> listarPictogramas() throws Exception;
    List<Prancha> listarPranchas() throws Exception;

    void registrarInteracao(String alunoId, String nomeAluno, List<String> rotulosFalados, String prancha) throws Exception;
    void definirPranchaAtiva(String turma, String nomePrancha, String professorEmail, boolean ativa) throws Exception;
    void criarPranchaComPictogramas(String nomePrancha, List<String> pictogramaIds, List<String> alunosVinculados, String professorEmail, String professorNome, String turma, boolean ativar) throws Exception;

    default void criarPranchaComPictogramas(String nomeAnterior, String nomePrancha, List<String> pictogramaIds, List<String> alunosVinculados, String professorEmail, String professorNome, String turma, boolean ativar) throws Exception {
        criarPranchaComPictogramas(nomePrancha, pictogramaIds, alunosVinculados, professorEmail, professorNome, turma, ativar);
    }
    void configurarAlunoPrancha(String alunoId, String pranchaDoDia, String tamanhoCartao, boolean modoVoz) throws Exception;
    Pictograma criarPictograma(String rotulo, String imagemUrl, String textoDescritivo, String categoria, String prancha, boolean ativa) throws Exception;
    Aluno criarOuAtualizarAluno(String id, String nome, String email, String senha, String turma, String status, String perfil, boolean lgpd, String prancha, String tamanhoCartao, boolean modoVoz) throws Exception;

    default String listarConsultasSqlJson() throws Exception {
        return "{\"ok\":false,\"consultas\":[]}";
    }

    default String executarConsultaSqlJson(int idConsulta) throws Exception {
        return "{\"ok\":false,\"error\":\"Nao implementado neste repositorio\"}";
    }
}
