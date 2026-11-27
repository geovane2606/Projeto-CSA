package br.edu.csa.repository;

import br.edu.csa.exception.DadosInvalidosException;
import br.edu.csa.exception.EntidadeNaoEncontradaException;
import br.edu.csa.exception.PersistenciaException;
import br.edu.csa.model.Instituicao;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe de Acesso a Dados (DAO) em Java 'Puro' utilizando exclusivamente JDBC.
 * Nenhuma anotação de ORM (@Entity) é utilizada — todas as operações de CRUD e
 * consultas do Dashboard são feitas por instruções SQL explícitas diretamente no MySQL.
 */
public class JdbcCrudDashboardDao {

    // Constantes dos nomes da tabela e colunas de Instituicao (sem acento)
    private static final String TAB_INSTITUICAO = "Instituicao";
    private static final String COL_NOME_INST   = "Nome_instituicao";
    private static final String COL_NOME_INST_RAW = "Nome_instituicao";
    private static final String COL_ID_INST     = "idInstituicao";
    private static final String COL_ID_INST_RAW = "idInstituicao";

    private final String jdbcUrl;
    private String dbUser;
    private String dbPassword;
    private boolean schemaInicializado = false;
    private boolean ultimoAcessoMySqlOnline = false;
    private String ultimoErroConexao = "";
    private String ultimoSqlExecutado = "";

    public static class ProfessorRegistro {
        public int id;
        public String nome;
        public String email;
        public String matricula;
        public String funcao;
        public String cargo;
        public long cnpjInstituicao;
        public String nomeInstituicao;
        public String turmaCodigo;

        public ProfessorRegistro(int id, String nome, String email, String matricula, String funcao,
                                 String cargo, long cnpjInstituicao, String nomeInstituicao, String turmaCodigo) {
            this.id = id;
            this.nome = nome;
            this.email = email;
            this.matricula = matricula;
            this.funcao = funcao;
            this.cargo = cargo;
            this.cnpjInstituicao = cnpjInstituicao;
            this.nomeInstituicao = nomeInstituicao;
            this.turmaCodigo = turmaCodigo;
        }
    }

    public static class AlunoRegistro {
        public int id;
        public String nome;
        public String matricula;
        public String nivelCognitivo;
        public int idTurma;
        public String codigoTurma;
        public String turno;
        public String email;
        public String statusAcesso;

        public AlunoRegistro(int id, String nome, String matricula, String nivelCognitivo,
                             int idTurma, String codigoTurma, String turno, String email, String statusAcesso) {
            this.id = id;
            this.nome = nome;
            this.matricula = matricula;
            this.nivelCognitivo = nivelCognitivo;
            this.idTurma = idTurma;
            this.codigoTurma = codigoTurma;
            this.turno = turno;
            this.email = email;
            this.statusAcesso = statusAcesso;
        }
    }

    public static class PictogramaRegistro {
        public int id;
        public String nome;
        public String descricao;
        public String urlPict;
        public int idCategoria;
        public String nomeCategoria;
        public String textoAudio;
        public boolean ativa;

        public PictogramaRegistro(int id, String nome, String descricao, String urlPict,
                                  int idCategoria, String nomeCategoria, String textoAudio, boolean ativa) {
            this.id = id;
            this.nome = nome;
            this.descricao = descricao;
            this.urlPict = urlPict;
            this.idCategoria = idCategoria;
            this.nomeCategoria = nomeCategoria;
            this.textoAudio = textoAudio;
            this.ativa = ativa;
        }
    }

    public static class ResultadoConsultaSql {
        public final String sqlExecutado;
        public final List<String> colunas;
        public final List<Object[]> linhas;
        public final Map<String, Integer> resumoGrafico;

        public ResultadoConsultaSql(String sqlExecutado, List<String> colunas, List<Object[]> linhas, Map<String, Integer> resumoGrafico) {
            this.sqlExecutado = sqlExecutado;
            this.colunas = colunas;
            this.linhas = linhas;
            this.resumoGrafico = resumoGrafico;
        }
    }

    private final List<Instituicao> memInstituicoes = new ArrayList<>();
    private final List<ProfessorRegistro> memProfessores = new ArrayList<>();
    private final List<AlunoRegistro> memAlunos = new ArrayList<>();
    private final List<PictogramaRegistro> memPictogramas = new ArrayList<>();

    public JdbcCrudDashboardDao() {
        this.jdbcUrl = carregarEnv("MYSQL_URL",
                "jdbc:mysql://localhost:3306/csa_db?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Recife&allowMultiQueries=true&allowPublicKeyRetrieval=true&useSSL=false");
        this.dbUser = carregarEnv("MYSQL_USER", "root");
        this.dbPassword = carregarEnv("MYSQL_PASSWORD", "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {}

        inicializarSeedMemoria();
        verificarOuInicializarBanco();
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getUltimoErroConexao() {
        return ultimoErroConexao;
    }

    public void salvarCredenciais(String novoUser, String novaSenha) {
        this.dbUser = (novoUser == null || novoUser.isBlank()) ? "root" : novoUser.trim();
        this.dbPassword = (novaSenha == null) ? "" : novaSenha;
        try {
            File env = new File(".env");
            List<String> linhas = env.exists() ? Files.readAllLines(env.toPath(), StandardCharsets.UTF_8) : new ArrayList<>();
            List<String> novas = new ArrayList<>();
            boolean achouUser = false;
            boolean achouPass = false;
            for (String l : linhas) {
                if (l.trim().startsWith("MYSQL_USER=")) {
                    novas.add("MYSQL_USER=" + this.dbUser);
                    achouUser = true;
                } else if (l.trim().startsWith("MYSQL_PASSWORD=")) {
                    novas.add("MYSQL_PASSWORD=" + this.dbPassword);
                    achouPass = true;
                } else {
                    novas.add(l);
                }
            }
            if (!achouUser) novas.add("MYSQL_USER=" + this.dbUser);
            if (!achouPass) novas.add("MYSQL_PASSWORD=" + this.dbPassword);
            Files.write(env.toPath(), novas, StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }

    private Connection getConnection() throws SQLException {
        DriverManager.setLoginTimeout(3);
        Connection conn = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
        ultimoAcessoMySqlOnline = true;
        ultimoErroConexao = "";
        return conn;
    }

    public boolean isMySqlOnline() {
        try (Connection ignored = getConnection()) {
            return true;
        } catch (SQLException e) {
            ultimoAcessoMySqlOnline = false;
            ultimoErroConexao = e.getMessage();
            return false;
        }
    }

    public String getUltimoSqlExecutado() {
        return ultimoSqlExecutado;
    }

    public synchronized void verificarOuInicializarBanco() {
        try (Connection conn = getConnection()) {
            boolean existeTabela = false;
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Aluno");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existeTabela = true;
                }
            } catch (SQLException ignored) {
                existeTabela = false;
            }

            if (!existeTabela) {
                File sqlFile = new File("database/schema_mysql.sql");
                if (sqlFile.exists()) {
                    String content = Files.readString(sqlFile.toPath(), StandardCharsets.UTF_8);
                    int idxConsultas = content.indexOf("-- AS 20 CONSULTAS SQL FOCO DO PROJETO CSA");
                    if (idxConsultas > 0) {
                        content = content.substring(0, idxConsultas);
                    }
                    StringBuilder stmtBuilder = new StringBuilder();
                    try (Statement st = conn.createStatement()) {
                        for (String line : content.split("\r?\n")) {
                            String trimmed = line.trim();
                            if (trimmed.isEmpty() || trimmed.startsWith("--")) continue;
                            stmtBuilder.append(line).append("\n");
                            if (trimmed.endsWith(";")) {
                                String sql = stmtBuilder.toString().trim();
                                stmtBuilder.setLength(0);
                                if (!sql.isEmpty()) {
                                    st.execute(sql);
                                }
                            }
                        }
                    }
                }
            }
            schemaInicializado = true;
            ultimoAcessoMySqlOnline = true;
        } catch (Exception e) {
            ultimoAcessoMySqlOnline = false;
            ultimoErroConexao = e.getMessage();
        }
    }

    private void inicializarSeedMemoria() {
        memInstituicoes.clear();
        memInstituicoes.add(new Instituicao(12345678000199L, "Escola Municipal de Educa\u00e7\u00e3o Inclusiva CSA", "Recife"));
        memInstituicoes.add(new Instituicao(98765432000155L, "Centro Educacional Especial Dom Bosco", "Olinda"));

        memProfessores.clear();
        memProfessores.add(new ProfessorRegistro(1, "Ana Costa", "ana.costa@escola.edu.br", "PROF-2026-001",
                "Professora de AEE", "Docente Educa\u00e7\u00e3o Especial", 12345678000199L, "Escola Municipal de Educa\u00e7\u00e3o Inclusiva CSA", "3A"));
        memProfessores.add(new ProfessorRegistro(2, "Carlos Mendes", "carlos.mendes@escola.edu.br", "PROF-2026-002",
                "Professor Regente Inclusivo", "Docente Ensino Fundamental I", 12345678000199L, "Escola Municipal de Educa\u00e7\u00e3o Inclusiva CSA", "3B"));
        memProfessores.add(new ProfessorRegistro(3, "Fernanda Lima", "fernanda.lima@escola.edu.br", "PROF-2026-003",
                "Coordenadora Pedag\u00f3gica CSA", "Especialista em CAA", 98765432000155L, "Centro Educacional Especial Dom Bosco", "4A"));

        memAlunos.clear();
        memAlunos.add(new AlunoRegistro(1, "Lucas Oliveira", "ALU-2026-0101", "TEA N\u00edvel 2 \u2014 Suporte Moderado", 1, "3A", "Matutino", "lucas@escola.edu.br", "Ativo"));
        memAlunos.add(new AlunoRegistro(2, "Sofia Santos", "ALU-2026-0102", "TEA N\u00edvel 1 \u2014 Suporte Leve", 1, "3A", "Matutino", "sofia@escola.edu.br", "Ativo"));
        memAlunos.add(new AlunoRegistro(3, "Miguel Ferreira", "ALU-2026-0103", "Paralisia Cerebral \u2014 Comprometimento Motor", 1, "3A", "Matutino", "miguel@escola.edu.br", "Ativo"));
        memAlunos.add(new AlunoRegistro(4, "Helena Costa", "ALU-2026-0104", "TEA N\u00edvel 2 \u2014 Suporte Moderado", 2, "3B", "Vespertino", "helena@escola.edu.br", "Pendente"));
        memAlunos.add(new AlunoRegistro(5, "Arthur Almeida", "ALU-2026-0105", "S\u00edndrome de Down \u2014 Leve", 2, "3B", "Vespertino", "arthur@escola.edu.br", "Ativo"));
        memAlunos.add(new AlunoRegistro(6, "Laura Rodrigues", "ALU-2026-0106", "TEA N\u00edvel 3 \u2014 Suporte Substancial", 3, "4A", "Matutino", "laura@escola.edu.br", "Pendente"));

        memPictogramas.clear();
        memPictogramas.add(new PictogramaRegistro(1, "Alfabeto (A-Z)", "Conjunto completo das letras do abeced\u00e1rio ARASAAC", "https://static.arasaac.org/pictograms/3050/3050_500.png", 1, "Conjunto de Letras", "Alfabeto de A a Z", true));
        memPictogramas.add(new PictogramaRegistro(2, "Vogais (A, E, I, O, U)", "Conjunto das cinco vogais do alfabeto", "https://static.arasaac.org/pictograms/39533/39533_500.png", 1, "Conjunto de Letras", "As vogais s\u00e3o A, E, I, O, U", true));
        memPictogramas.add(new PictogramaRegistro(3, "Consoantes", "Conjunto de consoantes para forma\u00e7\u00e3o de s\u00edlabas", "https://static.arasaac.org/pictograms/39535/39535_500.png", 1, "Conjunto de Letras", "Conjunto de consoantes", true));
        memPictogramas.add(new PictogramaRegistro(4, "Letras", "Conjunto de letras para montagem de palavras", "https://static.arasaac.org/pictograms/34361/34361_500.png", 1, "Conjunto de Letras", "Vamos formar palavras com as letras", true));
        memPictogramas.add(new PictogramaRegistro(5, "Letra Mai\u00fascula", "Indicador de mudan\u00e7a para letra mai\u00fascula", "https://static.arasaac.org/pictograms/39460/39460_500.png", 1, "Conjunto de Letras", "Letra mai\u00fascula", true));
        memPictogramas.add(new PictogramaRegistro(6, "N\u00fameros (1, 2, 3)", "Conjunto num\u00e9rico b\u00e1sico para alfabetiza\u00e7\u00e3o", "https://static.arasaac.org/pictograms/2879/2879_500.png", 1, "Conjunto de Letras", "N\u00fameros um, dois, tr\u00eas", true));
        memPictogramas.add(new PictogramaRegistro(7, "Sinais de Pontua\u00e7\u00e3o", "Conjunto de sinais ortogr\u00e1ficos e de pontua\u00e7\u00e3o", "https://static.arasaac.org/pictograms/34629/34629_500.png", 5, "Sinais de Pontua\u00e7\u00e3o", "Sinais de pontua\u00e7\u00e3o", true));
        memPictogramas.add(new PictogramaRegistro(8, "Letra A", "Primeira letra do alfabeto \u2014 Vogal A", "https://static.arasaac.org/pictograms/3049/3049_500.png", 2, "Vogais", "Letra A", true));
        memPictogramas.add(new PictogramaRegistro(9, "Letra B", "Consoante B mai\u00fascula ARASAAC", "https://static.arasaac.org/pictograms/3061/3061_500.png", 3, "Consoantes", "Letra B", true));
        memPictogramas.add(new PictogramaRegistro(10, "Letra C", "Consoante C mai\u00fascula ARASAAC", "https://static.arasaac.org/pictograms/3069/3069_500.png", 3, "Consoantes", "Letra C", true));
        memPictogramas.add(new PictogramaRegistro(11, "Letra \u00c7", "Consoante C-cedilha (\u00c7) para alfabetiza\u00e7\u00e3o em portugu\u00eas", "https://static.arasaac.org/pictograms/29078/29078_500.png", 3, "Consoantes", "Letra C cedilha", true));
        memPictogramas.add(new PictogramaRegistro(40, "Ponto de Interroga\u00e7\u00e3o (?)", "Sinal de pontua\u00e7\u00e3o para perguntas (?)", "https://static.arasaac.org/pictograms/3418/3418_500.png", 5, "Sinais de Pontua\u00e7\u00e3o", "Ponto de interroga\u00e7\u00e3o", true));
    }

    // =========================================================================
    // 1. CRUD COMPLETO — INSTITUIÇÃO (SQL PURO VIA JDBC)
    // =========================================================================

    public List<Instituicao> listarInstituicoes() {
        String sql = "SELECT CNPJ, " + COL_NOME_INST + ", Municipio FROM " + TAB_INSTITUICAO + " ORDER BY " + COL_NOME_INST + " ASC;";
        ultimoSqlExecutado = sql;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Instituicao> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Instituicao(
                        rs.getLong("CNPJ"),
                        rs.getString(COL_NOME_INST_RAW),
                        rs.getString("Municipio")
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memInstituicoes);
        }
    }

    public void inserirInstituicao(long cnpj, String nome, String municipio) throws Exception {
        Instituicao validada = new Instituicao(cnpj, nome, municipio);
        String sql = "INSERT INTO " + TAB_INSTITUICAO + " (CNPJ, " + COL_NOME_INST + ", Municipio) VALUES (?, ?, ?);";
        ultimoSqlExecutado = sql;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, validada.getCnpj());
            ps.setString(2, validada.getNomeInstituicao());
            ps.setString(3, validada.getMunicipio());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao cadastrar instituição (CNPJ " + validada.getCnpj() + ") no banco de dados.", e);
        }
        memInstituicoes.removeIf(i -> i.getCnpj() == validada.getCnpj());
        memInstituicoes.add(validada);
    }

    public void atualizarInstituicao(long cnpj, String nome, String municipio) throws Exception {
        Instituicao validada = new Instituicao(cnpj, nome, municipio);
        String sql = "UPDATE " + TAB_INSTITUICAO + " SET " + COL_NOME_INST + " = ?, Municipio = ? WHERE CNPJ = ?;";
        ultimoSqlExecutado = sql;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, validada.getNomeInstituicao());
            ps.setString(2, validada.getMunicipio());
            ps.setLong(3, validada.getCnpj());
            int afetados = ps.executeUpdate();
            if (afetados == 0) {
                throw new EntidadeNaoEncontradaException("Instituição", String.valueOf(cnpj));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar instituição (CNPJ " + validada.getCnpj() + ") no banco de dados.", e);
        }
        for (Instituicao i : memInstituicoes) {
            if (i.getCnpj() == validada.getCnpj()) {
                i.setNomeInstituicao(validada.getNomeInstituicao());
                i.setMunicipio(validada.getMunicipio());
            }
        }
    }

    public void excluirInstituicao(long cnpj) throws Exception {
        if (cnpj <= 0) {
            throw new DadosInvalidosException("cnpj", "Informe um CNPJ válido para exclusão.");
        }
        String sql = "DELETE FROM " + TAB_INSTITUICAO + " WHERE CNPJ = ?;";
        ultimoSqlExecutado = sql;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cnpj);
            int afetados = ps.executeUpdate();
            if (afetados == 0) {
                throw new EntidadeNaoEncontradaException("Instituição", String.valueOf(cnpj));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir instituição (CNPJ " + cnpj + ") no banco de dados.", e);
        }
        memInstituicoes.removeIf(i -> i.getCnpj() == cnpj);
    }

    // =========================================================================
    // 2. CRUD COMPLETO — PROFESSOR (SQL PURO VIA JDBC)
    // =========================================================================

    public List<ProfessorRegistro> listarProfessores() {
        String sql = "SELECT p.Id_professor, p.nome, p.email, p.matricula_professor, p.funcao, p.cargo, " +
                     "p." + COL_ID_INST + ", COALESCE(i." + COL_NOME_INST + ", 'N\u00e3o informada') AS nome_inst, p.turma_codigo " +
                     "FROM Professor p " +
                     "LEFT JOIN " + TAB_INSTITUICAO + " i ON p." + COL_ID_INST + " = i.CNPJ " +
                     "ORDER BY p.Id_professor ASC;";
        ultimoSqlExecutado = sql;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ProfessorRegistro> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new ProfessorRegistro(
                        rs.getInt("Id_professor"),
                        rs.getString("nome"),
                        rs.getString("email"),
                        rs.getString("matricula_professor"),
                        rs.getString("funcao"),
                        rs.getString("cargo"),
                        rs.getLong(COL_ID_INST_RAW),
                        rs.getString("nome_inst"),
                        rs.getString("turma_codigo") != null ? rs.getString("turma_codigo") : "3A"
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memProfessores);
        }
    }

    public void inserirProfessor(String nome, String email, String matricula, String funcao,
                                 String cargo, long cnpjInstituicao, String turmaCodigo) throws Exception {
        String sql = "INSERT INTO Professor (nome, email, senha, matricula_professor, funcao, cargo, " + COL_ID_INST + ", turma_codigo) " +
                     "VALUES (?, ?, '1234', ?, ?, ?, ?, ?);";
        ultimoSqlExecutado = sql;

        int idGerado = 1;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nome);
            ps.setString(2, email);
            ps.setString(3, matricula);
            ps.setString(4, funcao);
            ps.setString(5, cargo);
            ps.setLong(6, cnpjInstituicao);
            ps.setString(7, turmaCodigo);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) idGerado = keys.getInt(1);
            }
            garantirTurmaNoBanco(conn, turmaCodigo, idGerado, cnpjInstituicao);
        }

        String nomeInst = buscarNomeInstituicaoMemoria(cnpjInstituicao);
        memProfessores.add(new ProfessorRegistro(idGerado, nome, email, matricula, funcao, cargo, cnpjInstituicao, nomeInst, turmaCodigo));
    }

    public void atualizarProfessor(int idProfessor, String nome, String email, String matricula,
                                   String funcao, String cargo, long cnpjInstituicao, String turmaCodigo) throws Exception {
        String sql = "UPDATE Professor SET nome = ?, email = ?, matricula_professor = ?, funcao = ?, cargo = ?, " +
                     COL_ID_INST + " = ?, turma_codigo = ? WHERE Id_professor = ?;";
        ultimoSqlExecutado = sql;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, email);
            ps.setString(3, matricula);
            ps.setString(4, funcao);
            ps.setString(5, cargo);
            ps.setLong(6, cnpjInstituicao);
            ps.setString(7, turmaCodigo);
            ps.setInt(8, idProfessor);
            ps.executeUpdate();
            garantirTurmaNoBanco(conn, turmaCodigo, idProfessor, cnpjInstituicao);
        }

        String nomeInst = buscarNomeInstituicaoMemoria(cnpjInstituicao);
        for (ProfessorRegistro p : memProfessores) {
            if (p.id == idProfessor) {
                p.nome = nome;
                p.email = email;
                p.matricula = matricula;
                p.funcao = funcao;
                p.cargo = cargo;
                p.cnpjInstituicao = cnpjInstituicao;
                p.nomeInstituicao = nomeInst;
                p.turmaCodigo = turmaCodigo;
            }
        }
    }

    public void excluirProfessor(int idProfessor) throws Exception {
        String sql = "DELETE FROM Professor WHERE Id_professor = ?;";
        ultimoSqlExecutado = sql;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProfessor);
            ps.executeUpdate();
        }
        memProfessores.removeIf(p -> p.id == idProfessor);
    }

    // =========================================================================
    // 3. CRUD COMPLETO — ALUNO (SQL PURO VIA JDBC)
    // =========================================================================

    public List<AlunoRegistro> listarAlunos() {
        String sql = "SELECT a.Id_aluno, a.nome, a.matricula, a.NivelCognitivo, a.idTurma, " +
                     "COALESCE(t.codigo_turma, '3A') AS codigo_turma, COALESCE(t.Turno, 'Matutino') AS Turno, " +
                     "a.email, a.status_acesso " +
                     "FROM Aluno a " +
                     "LEFT JOIN Turma t ON a.idTurma = t.Id_turma " +
                     "ORDER BY a.Id_aluno ASC;";
        ultimoSqlExecutado = sql;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<AlunoRegistro> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new AlunoRegistro(
                        rs.getInt("Id_aluno"),
                        rs.getString("nome"),
                        rs.getString("matricula"),
                        rs.getString("NivelCognitivo"),
                        rs.getInt("idTurma"),
                        rs.getString("codigo_turma"),
                        rs.getString("Turno"),
                        rs.getString("email") != null ? rs.getString("email") : "",
                        rs.getString("status_acesso") != null ? rs.getString("status_acesso") : "Ativo"
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memAlunos);
        }
    }

    public void inserirAluno(String nome, String matricula, String nivelCognitivo,
                             String codigoTurma, String email, String statusAcesso) throws Exception {
        String sql = "INSERT INTO Aluno (nome, matricula, NivelCognitivo, idTurma, email, status_acesso) " +
                     "VALUES (?, ?, ?, ?, ?, ?);";
        ultimoSqlExecutado = sql;

        int novoId = 1;
        int idTurmaBanco;
        try (Connection conn = getConnection()) {
            idTurmaBanco = buscarOuCriarTurmaPorCodigo(conn, codigoTurma);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nome);
                ps.setString(2, matricula);
                ps.setString(3, nivelCognitivo);
                ps.setInt(4, idTurmaBanco);
                ps.setString(5, email);
                ps.setString(6, statusAcesso);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) novoId = keys.getInt(1);
                }
            }
        }

        String turnoPadrao = "3B".equalsIgnoreCase(codigoTurma) ? "Vespertino" : "Matutino";
        memAlunos.add(new AlunoRegistro(novoId, nome, matricula, nivelCognitivo, idTurmaBanco, codigoTurma, turnoPadrao, email, statusAcesso));
    }

    public void atualizarAluno(int idAluno, String nome, String matricula, String nivelCognitivo,
                               String codigoTurma, String email, String statusAcesso) throws Exception {
        String sql = "UPDATE Aluno SET nome = ?, matricula = ?, NivelCognitivo = ?, idTurma = ?, email = ?, status_acesso = ? " +
                     "WHERE Id_aluno = ?;";
        ultimoSqlExecutado = sql;

        int idTurmaBanco;
        try (Connection conn = getConnection()) {
            idTurmaBanco = buscarOuCriarTurmaPorCodigo(conn, codigoTurma);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nome);
                ps.setString(2, matricula);
                ps.setString(3, nivelCognitivo);
                ps.setInt(4, idTurmaBanco);
                ps.setString(5, email);
                ps.setString(6, statusAcesso);
                ps.setInt(7, idAluno);
                ps.executeUpdate();
            }
        }

        for (AlunoRegistro a : memAlunos) {
            if (a.id == idAluno) {
                a.nome = nome;
                a.matricula = matricula;
                a.nivelCognitivo = nivelCognitivo;
                a.idTurma = idTurmaBanco;
                a.codigoTurma = codigoTurma;
                a.email = email;
                a.statusAcesso = statusAcesso;
            }
        }
    }

    public void excluirAluno(int idAluno) throws Exception {
        String sql = "DELETE FROM Aluno WHERE Id_aluno = ?;";
        ultimoSqlExecutado = sql;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAluno);
            ps.executeUpdate();
        }
        memAlunos.removeIf(a -> a.id == idAluno);
    }

    // =========================================================================
    // 4. CRUD COMPLETO — PICTOGRAMA (SQL PURO VIA JDBC)
    // =========================================================================

    public List<PictogramaRegistro> listarPictogramas() {
        String sql = "SELECT p.Id_pictograma, p.nome_pictograma, p.Descricao_pictograma, p.URL_pict, " +
                     "p.idCATEGORIA, COALESCE(c.nome_categoria, 'Necessidade') AS nome_categoria, p.texto_audio, p.ativa " +
                     "FROM Pictograma p " +
                     "LEFT JOIN CATEGORIA c ON p.idCATEGORIA = c.Id_categoria " +
                     "ORDER BY p.Id_pictograma ASC;";
        ultimoSqlExecutado = sql;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<PictogramaRegistro> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new PictogramaRegistro(
                        rs.getInt("Id_pictograma"),
                        rs.getString("nome_pictograma"),
                        rs.getString("Descricao_pictograma") != null ? rs.getString("Descricao_pictograma") : "",
                        rs.getString("URL_pict") != null ? rs.getString("URL_pict") : "",
                        rs.getInt("idCATEGORIA"),
                        rs.getString("nome_categoria"),
                        rs.getString("texto_audio") != null ? rs.getString("texto_audio") : "",
                        rs.getBoolean("ativa")
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memPictogramas);
        }
    }

    public void inserirPictograma(String nome, String descricao, String urlPict,
                                  String nomeCategoria, String textoAudio, boolean ativa) throws Exception {
        String sql = "INSERT INTO Pictograma (nome_pictograma, Descricao_pictograma, URL_pict, DataCadastro, idCATEGORIA, texto_audio, ativa) " +
                     "VALUES (?, ?, ?, NOW(), ?, ?, ?);";
        ultimoSqlExecutado = sql;

        int novoId = 1;
        int idCatBanco;
        try (Connection conn = getConnection()) {
            idCatBanco = buscarOuCriarCategoria(conn, nomeCategoria);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nome);
                ps.setString(2, descricao);
                ps.setString(3, urlPict);
                ps.setInt(4, idCatBanco);
                ps.setString(5, textoAudio);
                ps.setBoolean(6, ativa);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) novoId = keys.getInt(1);
                }
            }
        }
        memPictogramas.add(new PictogramaRegistro(novoId, nome, descricao, urlPict, idCatBanco, nomeCategoria, textoAudio, ativa));
    }

    public void atualizarPictograma(int idPictograma, String nome, String descricao, String urlPict,
                                    String nomeCategoria, String textoAudio, boolean ativa) throws Exception {
        String sql = "UPDATE Pictograma SET nome_pictograma = ?, Descricao_pictograma = ?, URL_pict = ?, " +
                     "idCATEGORIA = ?, texto_audio = ?, ativa = ? WHERE Id_pictograma = ?;";
        ultimoSqlExecutado = sql;

        int idCatBanco;
        try (Connection conn = getConnection()) {
            idCatBanco = buscarOuCriarCategoria(conn, nomeCategoria);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nome);
                ps.setString(2, descricao);
                ps.setString(3, urlPict);
                ps.setInt(4, idCatBanco);
                ps.setString(5, textoAudio);
                ps.setBoolean(6, ativa);
                ps.setInt(7, idPictograma);
                ps.executeUpdate();
            }
        }

        for (PictogramaRegistro p : memPictogramas) {
            if (p.id == idPictograma) {
                p.nome = nome;
                p.descricao = descricao;
                p.urlPict = urlPict;
                p.idCategoria = idCatBanco;
                p.nomeCategoria = nomeCategoria;
                p.textoAudio = textoAudio;
                p.ativa = ativa;
            }
        }
    }

    public void excluirPictograma(int idPictograma) throws Exception {
        String sql = "DELETE FROM Pictograma WHERE Id_pictograma = ?;";
        ultimoSqlExecutado = sql;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPictograma);
            ps.executeUpdate();
        }
        memPictogramas.removeIf(p -> p.id == idPictograma);
    }

    // =========================================================================
    // 5. DASHBOARD & CONSULTA SQL DA DISCIPLINA DE BANCO DE DADOS
    // =========================================================================

    public int[] obterContadoresResumoDashboard() {
        int inst = memInstituicoes.size();
        int prof = memProfessores.size();
        int alun = memAlunos.size();
        int pict = memPictogramas.size();

        try (Connection conn = getConnection()) {
            inst = contarTabela(conn, "SELECT COUNT(*) FROM " + TAB_INSTITUICAO);
            prof = contarTabela(conn, "SELECT COUNT(*) FROM Professor");
            alun = contarTabela(conn, "SELECT COUNT(*) FROM Aluno");
            pict = contarTabela(conn, "SELECT COUNT(*) FROM Pictograma");
        } catch (SQLException ignored) {}

        return new int[]{inst, prof, alun, pict};
    }

    private int contarTabela(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public ResultadoConsultaSql executarConsultaDashboardAlunosTurmasProfessores(
            Long filtroCnpjInstituicao, String filtroTurno, String termoBusca) {

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT \n")
           .append("    a.nome AS nome_aluno,\n")
           .append("    a.matricula,\n")
           .append("    a.NivelCognitivo AS nivel_cognitivo,\n")
           .append("    t.codigo_turma AS turma,\n")
           .append("    t.Ano_letivo,\n")
           .append("    t.Turno,\n")
           .append("    p.nome AS professor_responsavel,\n")
           .append("    p.funcao AS cargo_docente,\n")
           .append("    i.").append(COL_NOME_INST).append(" AS instituicao,\n")
           .append("    i.Municipio\n")
           .append("FROM Aluno a\n")
           .append("INNER JOIN Turma t ON a.idTurma = t.Id_turma\n")
           .append("INNER JOIN Professor p ON t.idProfessor = p.Id_professor\n")
           .append("INNER JOIN ").append(TAB_INSTITUICAO).append(" i ON t.IdInstituicao = i.CNPJ\n")
           .append("WHERE 1=1");

        List<Object> params = new ArrayList<>();
        if (filtroCnpjInstituicao != null && filtroCnpjInstituicao > 0) {
            sql.append("\n  AND i.CNPJ = ?");
            params.add(filtroCnpjInstituicao);
        }
        if (filtroTurno != null && !filtroTurno.isBlank() && !"Todos".equalsIgnoreCase(filtroTurno)) {
            sql.append("\n  AND t.Turno = ?");
            params.add(filtroTurno);
        }
        if (termoBusca != null && !termoBusca.isBlank()) {
            sql.append("\n  AND (a.nome LIKE ? OR a.matricula LIKE ? OR p.nome LIKE ? OR a.NivelCognitivo LIKE ?)");
            String like = "%" + termoBusca.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("\nORDER BY a.nome ASC;");

        String sqlFormatado = formatarSqlComParametros(sql.toString(), params);
        ultimoSqlExecutado = sqlFormatado;

        List<String> colunas = List.of(
                "Nome do Aluno", "Matr\u00edcula", "Perfil / Suporte", "Turma",
                "Ano Letivo", "Turno", "Professor", "Fun\u00e7\u00e3o", "Institui\u00e7\u00e3o", "Munic\u00edpio"
        );
        List<Object[]> linhas = new ArrayList<>();
        Map<String, Integer> resumoGrafico = new LinkedHashMap<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String instNome = rs.getString("instituicao");
                    String turmaCod = rs.getString("turma");
                    String chaveGrafico = turmaCod + " \u2014 " + instNome;
                    resumoGrafico.put(chaveGrafico, resumoGrafico.getOrDefault(chaveGrafico, 0) + 1);

                    linhas.add(new Object[]{
                            rs.getString("nome_aluno"),
                            rs.getString("matricula"),
                            rs.getString("nivel_cognitivo"),
                            turmaCod,
                            rs.getInt("Ano_letivo"),
                            rs.getString("Turno"),
                            rs.getString("professor_responsavel"),
                            rs.getString("cargo_docente"),
                            instNome,
                            rs.getString("Municipio")
                    });
                }
            }
            return new ResultadoConsultaSql(sqlFormatado, colunas, linhas, resumoGrafico);
        } catch (SQLException e) {
            for (AlunoRegistro a : memAlunos) {
                ProfessorRegistro prof = memProfessores.stream()
                        .filter(p -> p.turmaCodigo.equalsIgnoreCase(a.codigoTurma))
                        .findFirst()
                        .orElse(memProfessores.isEmpty() ? null : memProfessores.get(0));
                long cnpj = prof != null ? prof.cnpjInstituicao : 12345678000199L;
                Instituicao inst = memInstituicoes.stream()
                        .filter(it -> it.getCnpj() == cnpj)
                        .findFirst()
                        .orElse(new Instituicao(cnpj, "Escola Municipal CSA", "Recife"));

                if (filtroCnpjInstituicao != null && filtroCnpjInstituicao > 0 && inst.getCnpj() != filtroCnpjInstituicao) {
                    continue;
                }
                if (filtroTurno != null && !filtroTurno.isBlank() && !"Todos".equalsIgnoreCase(filtroTurno)
                        && !a.turno.equalsIgnoreCase(filtroTurno)) {
                    continue;
                }
                if (termoBusca != null && !termoBusca.isBlank()) {
                    String q = termoBusca.toLowerCase();
                    String nomeProf = prof != null ? prof.nome.toLowerCase() : "";
                    if (!a.nome.toLowerCase().contains(q)
                            && !a.matricula.toLowerCase().contains(q)
                            && !a.nivelCognitivo.toLowerCase().contains(q)
                            && !nomeProf.contains(q)) {
                        continue;
                    }
                }

                String chaveGrafico = a.codigoTurma + " \u2014 " + inst.getNomeInstituicao();
                resumoGrafico.put(chaveGrafico, resumoGrafico.getOrDefault(chaveGrafico, 0) + 1);

                linhas.add(new Object[]{
                        a.nome,
                        a.matricula,
                        a.nivelCognitivo,
                        a.codigoTurma,
                        2026,
                        a.turno,
                        prof != null ? prof.nome : "Ana Costa",
                        prof != null ? prof.funcao : "Professora de AEE",
                        inst.getNomeInstituicao(),
                        inst.getMunicipio()
                });
            }
            return new ResultadoConsultaSql(sqlFormatado, colunas, linhas, resumoGrafico);
        }
    }

    // =========================================================================
    // MÉTODOS AUXILIARES DE INTEGRIDADE REFERENCIAL (TURMA E CATEGORIA)
    // =========================================================================

    private void garantirTurmaNoBanco(Connection conn, String codigoTurma, int idProfessor, long cnpjInstituicao) {
        String cod = (codigoTurma == null || codigoTurma.isBlank()) ? "3A" : codigoTurma.trim();
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_turma FROM Turma WHERE codigo_turma = ? LIMIT 1")) {
            ps.setString(1, cod);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return;
            }
        } catch (SQLException ignored) {}

        String turno = cod.toUpperCase().endsWith("B") ? "Vespertino" : "Matutino";
        try (PreparedStatement psIns = conn.prepareStatement(
                "INSERT INTO Turma (codigo_turma, Ano_letivo, Turno, idProfessor, IdInstituicao) VALUES (?, 2026, ?, ?, ?)")) {
            psIns.setString(1, cod);
            psIns.setString(2, turno);
            psIns.setInt(3, idProfessor);
            psIns.setLong(4, cnpjInstituicao);
            psIns.executeUpdate();
        } catch (SQLException ignored) {}
    }

    private int buscarOuCriarTurmaPorCodigo(Connection conn, String codigoTurma) {
        String cod = (codigoTurma == null || codigoTurma.isBlank()) ? "3A" : codigoTurma.trim();
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_turma FROM Turma WHERE codigo_turma = ? LIMIT 1")) {
            ps.setString(1, cod);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {}

        int idProf = 1;
        long cnpj = 12345678000199L;
        try (PreparedStatement psP = conn.prepareStatement("SELECT Id_professor, " + COL_ID_INST + " FROM Professor LIMIT 1");
             ResultSet rsP = psP.executeQuery()) {
            if (rsP.next()) {
                idProf = rsP.getInt(1);
                cnpj = rsP.getLong(2);
            }
        } catch (SQLException ignored) {}

        String turno = cod.toUpperCase().endsWith("B") ? "Vespertino" : "Matutino";
        try (PreparedStatement psIns = conn.prepareStatement(
                "INSERT INTO Turma (codigo_turma, Ano_letivo, Turno, idProfessor, IdInstituicao) VALUES (?, 2026, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            psIns.setString(1, cod);
            psIns.setString(2, turno);
            psIns.setInt(3, idProf);
            psIns.setLong(4, cnpj);
            psIns.executeUpdate();
            try (ResultSet keys = psIns.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException ignored) {}
        return 1;
    }

    private int buscarOuCriarCategoria(Connection conn, String nomeCategoria) {
        String cat = (nomeCategoria == null || nomeCategoria.isBlank()) ? "Necessidade" : nomeCategoria.trim();
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_categoria FROM CATEGORIA WHERE nome_categoria = ? LIMIT 1")) {
            ps.setString(1, cat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {}

        try (PreparedStatement psIns = conn.prepareStatement(
                "INSERT INTO CATEGORIA (nome_categoria, URL_icone, idPranchas) VALUES (?, '', NULL)",
                Statement.RETURN_GENERATED_KEYS)) {
            psIns.setString(1, cat);
            psIns.executeUpdate();
            try (ResultSet keys = psIns.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException ignored) {}
        return 1;
    }

    private String buscarNomeInstituicaoMemoria(long cnpj) {
        return memInstituicoes.stream()
                .filter(i -> i.getCnpj() == cnpj)
                .map(Instituicao::getNomeInstituicao)
                .findFirst()
                .orElse("Institui\u00e7\u00e3o " + cnpj);
    }

    private String formatarSqlComParametros(String sql, List<Object> params) {
        String res = sql;
        for (Object p : params) {
            String val = (p instanceof Number) ? p.toString() : "'" + p.toString().replace("'", "''") + "'";
            res = res.replaceFirst("\\?", val);
        }
        return res;
    }

    private static String carregarEnv(String chave, String valorPadrao) {
        try {
            File env = new File(".env");
            if (env.exists()) {
                for (String line : Files.readAllLines(env.toPath(), StandardCharsets.UTF_8)) {
                    String t = line.trim();
                    if (t.isEmpty() || t.startsWith("#")) continue;
                    if (t.startsWith(chave + "=")) {
                        String val = t.substring((chave + "=").length()).trim();
                        if (!val.isEmpty()) return val;
                    }
                }
            }
        } catch (Exception ignored) {}
        String sys = System.getenv(chave);
        return (sys != null && !sys.isBlank()) ? sys : valorPadrao;
    }
}
