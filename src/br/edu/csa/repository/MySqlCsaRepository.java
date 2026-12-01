package br.edu.csa.repository;

import br.edu.csa.exception.DadosInvalidosException;
import br.edu.csa.exception.EntidadeNaoEncontradaException;
import br.edu.csa.exception.PersistenciaException;
import br.edu.csa.model.Aluno;
import br.edu.csa.model.Pictograma;
import br.edu.csa.model.Prancha;
import br.edu.csa.model.Professor;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Implementação JDBC (MySQL) da interface CsaRepository alinhada ao schema_mysql.sql
 * e às 20 consultas SQL analíticas e operacionais do Projeto CSA.
 */
public class MySqlCsaRepository implements CsaRepository {

    private final String jdbcUrl;
    private final String dbUser;
    private final String dbPassword;
    private boolean schemaChecked = false;

    // Espelho em memória para fallback transparente caso o serviço MySQL (porta 3306) ainda não esteja iniciado
    private final List<Aluno> memAlunos = new ArrayList<>();
    private final List<Professor> memProfs = new ArrayList<>();
    private final List<Pictograma> memPics = new ArrayList<>();
    private final List<Prancha> memPranchas = new ArrayList<>();

    public static class ConsultaSqlDef {
        public final int id;
        public final String titulo;
        public final String categoria;
        public final String sql;

        public ConsultaSqlDef(int id, String titulo, String categoria, String sql) {
            this.id = id;
            this.titulo = titulo;
            this.categoria = categoria;
            this.sql = sql;
        }
    }

    public static final List<ConsultaSqlDef> CONSULTAS = Arrays.asList(
        new ConsultaSqlDef(1, "1. Listagem de alunos com nível cognitivo e turma", "Alunos & Turmas",
            "SELECT \n    Id_aluno,\n    nome,\n    matricula,\n    NivelCognitivo,\n    idTurma\nFROM Aluno\nORDER BY nome ASC;"),
        new ConsultaSqlDef(2, "2. Professores vinculados a instituições específicas (IN)", "Professores & Instituições",
            "SELECT \n    p.Id_professor,\n    p.matricula_professor,\n    p.funcao,\n    p.cargo,\n    i.Nome_instituicao,\n    i.Municipio\nFROM Professor p\nINNER JOIN Instituicao i ON p.idInstituicao = i.CNPJ\nWHERE i.CNPJ IN (1868811000171, 98765432000155);"),
        new ConsultaSqlDef(3, "3. Alunos acompanhados por suas turmas, turnos e professores", "Alunos & Turmas",
            "SELECT \n    a.nome AS nome_aluno,\n    a.matricula,\n    t.Ano_letivo,\n    t.Turno,\n    p.funcao AS cargo_docente\nFROM Aluno a\nINNER JOIN Turma t ON a.idTurma = t.Id_turma\nINNER JOIN Professor p ON t.idProfessor = p.Id_professor;"),
        new ConsultaSqlDef(4, "4. Responsáveis e situação do aceite de termos de uso", "Termos LGPD & Responsáveis",
            "SELECT \n    r.nome_parente,\n    r.Grau_parentesco,\n    r.telefone,\n    a.nome AS nome_aluno,\n    t.Aceite,\n    t.dataAceite,\n    t.VersaoTermos\nFROM Termos t\nINNER JOIN Responsavel r ON t.idResponsavel = r.Id_responsavel\nINNER JOIN Aluno a ON t.idAluno = a.Id_aluno;"),
        new ConsultaSqlDef(5, "5. Alunos com termos pendentes ou não aceitos", "Termos LGPD & Responsáveis",
            "SELECT \n    a.Id_aluno,\n    a.nome AS nome_aluno,\n    r.nome_parente,\n    r.email AS email_responsavel,\n    t.Aceite\nFROM Aluno a\nLEFT JOIN Termos t ON a.Id_aluno = t.idAluno\nLEFT JOIN Responsavel r ON t.idResponsavel = r.Id_responsavel\nWHERE t.Aceite IS NULL OR t.Aceite = FALSE;"),
        new ConsultaSqlDef(6, "6. Pictogramas disponíveis organizados por categoria", "Pictogramas & Pranchas",
            "SELECT \n    c.nome_categoria,\n    p.nome_pictograma,\n    p.Descricao_pictograma,\n    p.URL_pict,\n    p.DataCadastro\nFROM Pictograma p\nINNER JOIN CATEGORIA c ON p.idCATEGORIA = c.Id_categoria\nORDER BY c.nome_categoria, p.nome_pictograma;"),
        new ConsultaSqlDef(7, "7. Pranchas ativas (com sessões registradas) vinculadas às suas categorias temáticas (SOME)", "Pictogramas & Pranchas",
            "SELECT \n    pr.Id_prancha,\n    pr.nome_prancha,\n    pr.descricao,\n    c.nome_categoria,\n    c.URL_icone\nFROM Pranchas pr\nINNER JOIN CATEGORIA c ON c.idPranchas = pr.Id_prancha\nWHERE pr.StatusPrancha = TRUE\n  AND pr.Id_prancha = SOME (\n      SELECT idPrancha\n      FROM Sessao_Uso_Prancha\n  );"),
        new ConsultaSqlDef(8, "8. Histórico de sessões de uso realizadas por aluno com duração acima de alguma sessão da prancha 2 (ANY)", "Sessões & Interações",
            "SELECT \n    s.Id_sessao,\n    a.nome AS nome_aluno,\n    pr.nome_prancha,\n    s.Data_hora_inicio,\n    s.Data_hora_fim,\n    TIMESTAMPDIFF(MINUTE, s.Data_hora_inicio, s.Data_hora_fim) AS duracao_minutos\nFROM Sessao_Uso_Prancha s\nINNER JOIN Aluno a ON s.idAluno = a.Id_aluno\nINNER JOIN Pranchas pr ON s.idPrancha = pr.Id_prancha\nWHERE TIMESTAMPDIFF(MINUTE, s.Data_hora_inicio, s.Data_hora_fim) > ANY (\n    SELECT TIMESTAMPDIFF(MINUTE, Data_hora_inicio, Data_hora_fim)\n    FROM Sessao_Uso_Prancha\n    WHERE idPrancha = 2\n)\nORDER BY s.Data_hora_inicio DESC;"),
        new ConsultaSqlDef(9, "9. Detalhamento dos toques e pictogramas selecionados em uma sessão", "Sessões & Interações",
            "SELECT \n    h.id_interacao_aluno,\n    h.idSessao_Uso_Prancha,\n    pic.nome_pictograma,\n    h.tipo_toque,\n    h.toque_com_audio,\n    h.times_toque,\n    h.tempo_resposta\nFROM Historico_Interacao_Cartao h\nINNER JOIN Pictograma pic ON h.idPictograma = pic.Id_pictograma\nWHERE h.idSessao_Uso_Prancha = 15\nORDER BY h.times_toque ASC;"),
        new ConsultaSqlDef(10, "10. Dispositivos utilizados pelos professores para editar/interagir com pranchas", "Professores & Instituições",
            "SELECT \n    p.matricula_professor,\n    pr.nome_prancha,\n    i.dispositivo,\n    i.dataHora\nFROM Interacao i\nINNER JOIN Professor p ON i.idProfessor = p.Id_professor\nINNER JOIN Pranchas pr ON i.idPranchas = pr.Id_prancha\nORDER BY i.dataHora DESC;"),
        new ConsultaSqlDef(11, "11. Quantidade de alunos distribuídos por nível cognitivo", "Indicadores & Estatísticas",
            "SELECT \n    NivelCognitivo,\n    COUNT(Id_aluno) AS total_alunos\nFROM Aluno\nGROUP BY NivelCognitivo\nORDER BY total_alunos DESC;"),
        new ConsultaSqlDef(12, "12. Ranking dos pictogramas mais utilizados pelos alunos (HAVING)", "Indicadores & Estatísticas",
            "SELECT \n    pic.Id_pictograma,\n    pic.nome_pictograma,\n    c.nome_categoria,\n    COUNT(h.id_interacao_aluno) AS total_toques\nFROM Historico_Interacao_Cartao h\nINNER JOIN Pictograma pic ON h.idPictograma = pic.Id_pictograma\nINNER JOIN CATEGORIA c ON pic.idCATEGORIA = c.Id_categoria\nGROUP BY pic.Id_pictograma, pic.nome_pictograma, c.nome_categoria\nHAVING COUNT(h.id_interacao_aluno) >= 2\nORDER BY total_toques DESC\nLIMIT 10;"),
        new ConsultaSqlDef(13, "13. Média e soma de tempo de resposta dos alunos por tipo de toque", "Indicadores & Estatísticas",
            "SELECT \n    tipo_toque,\n    toque_com_audio,\n    COUNT(*) AS total_interacoes,\n    SUM(TIME_TO_SEC(TIMEDIFF(tempo_resposta, times_toque))) AS soma_segundos_resposta,\n    AVG(TIME_TO_SEC(TIMEDIFF(tempo_resposta, times_toque))) AS media_segundos_resposta\nFROM Historico_Interacao_Cartao\nGROUP BY tipo_toque, toque_com_audio;"),
        new ConsultaSqlDef(14, "14. Engajamento por prancha (total de sessões e soma de minutos de uso)", "Indicadores & Estatísticas",
            "SELECT \n    pr.Id_prancha,\n    pr.nome_prancha,\n    COUNT(s.Id_sessao) AS total_sessoes,\n    COALESCE(SUM(TIMESTAMPDIFF(MINUTE, s.Data_hora_inicio, s.Data_hora_fim)), 0) AS soma_minutos_uso\nFROM Pranchas pr\nLEFT JOIN Sessao_Uso_Prancha s ON pr.Id_prancha = s.idPrancha\nGROUP BY pr.Id_prancha, pr.nome_prancha\nORDER BY total_sessoes DESC;"),
        new ConsultaSqlDef(15, "15. Alunos que nunca participaram de nenhuma sessão de uso (NOT IN)", "Alunos & Turmas",
            "SELECT \n    a.Id_aluno,\n    a.nome,\n    a.matricula,\n    t.Turno\nFROM Aluno a\nINNER JOIN Turma t ON a.idTurma = t.Id_turma\nWHERE a.Id_aluno NOT IN (\n    SELECT DISTINCT s.idAluno\n    FROM Sessao_Uso_Prancha s\n);"),
        new ConsultaSqlDef(16, "16. Total de turmas e alunos gerenciados por cada professor", "Professores & Instituições",
            "SELECT \n    p.Id_professor,\n    p.matricula_professor,\n    COUNT(DISTINCT t.Id_turma) AS total_turmas,\n    COUNT(a.Id_aluno) AS total_alunos\nFROM Professor p\nLEFT JOIN Turma t ON p.Id_professor = t.idProfessor\nLEFT JOIN Aluno a ON t.Id_turma = a.idTurma\nGROUP BY p.Id_professor, p.matricula_professor;"),
        new ConsultaSqlDef(17, "17. Frequência de sessões de uso realizadas nos últimos 30 dias", "Sessões & Interações",
            "SELECT \n    DATE(Data_hora_inicio) AS data_sessao,\n    COUNT(Id_sessao) AS quantidade_sessoes\nFROM Sessao_Uso_Prancha\nWHERE Data_hora_inicio >= DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY)\nGROUP BY DATE(Data_hora_inicio)\nORDER BY data_sessao DESC;"),
        new ConsultaSqlDef(18, "18. Alunos com maior volume de interações sonoras (HAVING + ALL)", "Sessões & Interações",
            "SELECT \n    a.Id_aluno,\n    a.nome AS nome_aluno,\n    COUNT(h.id_interacao_aluno) AS interacoes_com_audio\nFROM Aluno a\nINNER JOIN Sessao_Uso_Prancha s ON a.Id_aluno = s.idAluno\nINNER JOIN Historico_Interacao_Cartao h ON s.Id_sessao = h.idSessao_Uso_Prancha\nWHERE h.toque_com_audio = TRUE\nGROUP BY a.Id_aluno, a.nome\nHAVING COUNT(h.id_interacao_aluno) >= ALL (\n    SELECT COUNT(h2.id_interacao_aluno)\n    FROM Sessao_Uso_Prancha s2\n    INNER JOIN Historico_Interacao_Cartao h2 ON s2.Id_sessao = h2.idSessao_Uso_Prancha\n    WHERE h2.toque_com_audio = TRUE\n    GROUP BY s2.idAluno\n)\nORDER BY interacoes_com_audio DESC;"),
        new ConsultaSqlDef(19, "19. Densidade institucional: turmas e municípios atendidos", "Professores & Instituições",
            "SELECT \n    i.Nome_instituicao,\n    i.Municipio,\n    COUNT(DISTINCT t.Id_turma) AS total_turmas,\n    COUNT(DISTINCT p.Id_professor) AS total_professores\nFROM Instituicao i\nLEFT JOIN Turma t ON i.CNPJ = t.IdInstituicao\nLEFT JOIN Professor p ON i.CNPJ = p.idInstituicao\nGROUP BY i.CNPJ, i.Nome_instituicao, i.Municipio;"),
        new ConsultaSqlDef(20, "20. Auditoria completa de sessões por aluno com contagem de toques", "Sessões & Interações",
            "SELECT \n    s.Id_sessao,\n    a.nome AS aluno,\n    pr.nome_prancha,\n    s.Data_hora_inicio,\n    COUNT(h.id_interacao_aluno) AS total_toques_registrados,\n    MAX(h.times_toque) AS ultimo_toque\nFROM Sessao_Uso_Prancha s\nINNER JOIN Aluno a ON s.idAluno = a.Id_aluno\nINNER JOIN Pranchas pr ON s.idPrancha = pr.Id_prancha\nLEFT JOIN Historico_Interacao_Cartao h ON s.Id_sessao = h.idSessao_Uso_Prancha\nGROUP BY s.Id_sessao, a.nome, pr.nome_prancha, s.Data_hora_inicio\nORDER BY s.Id_sessao DESC;")
    );

    public MySqlCsaRepository(String jdbcUrl, String dbUser, String dbPassword) {
        this.jdbcUrl = jdbcUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {}
        inicializarMemoriaSeed();
        tentarInicializarBancoMySql();
    }

    private Connection getConnection() throws SQLException {
        DriverManager.setLoginTimeout(2);
        return DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
    }

    private synchronized void tentarInicializarBancoMySql() {
        if (schemaChecked) return;
        try (Connection conn = getConnection()) {
            boolean temTabelaAluno = false;
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Aluno");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    temTabelaAluno = true;
                }
            } catch (SQLException ignored) {
                temTabelaAluno = false;
            }

            if (!temTabelaAluno) {
                System.out.println("[MySQL] Inicializando banco csa_db com database/schema_mysql.sql...");
                executarScriptSchema(conn);
                System.out.println("[MySQL] Tabelas e dados iniciais criados com sucesso!");
            } else {
                System.out.println("[MySQL] Conectado com sucesso ao banco csa_db em localhost:3306!");
            }
            schemaChecked = true;
        } catch (Exception e) {
            System.out.println("[MySQL] Aviso: MySQL (localhost:3306) ainda nao iniciado (" + e.getMessage() + ").");
            System.out.println("[MySQL] Usando dados do schema_mysql.sql em memoria ate que o MySQL seja iniciado.");
        }
    }

    private void executarScriptSchema(Connection conn) throws PersistenciaException {
        File sqlFile = new File("database/schema_mysql.sql");
        if (!sqlFile.exists()) return;
        boolean autoCommitOriginal = true;
        try {
            autoCommitOriginal = conn.getAutoCommit();
            String content = Files.readString(sqlFile.toPath(), StandardCharsets.UTF_8);
            int idxConsultas = content.indexOf("-- AS 20 CONSULTAS SQL FOCO DO PROJETO CSA");
            if (idxConsultas > 0) {
                content = content.substring(0, idxConsultas);
            }
            StringBuilder currentStmt = new StringBuilder();
            try (Statement stmt = conn.createStatement()) {
                for (String line : content.split("\r?\n")) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) continue;
                    currentStmt.append(line).append("\n");
                    if (trimmed.endsWith(";")) {
                        String sql = currentStmt.toString().trim();
                        currentStmt.setLength(0);
                        if (!sql.isEmpty()) {
                            stmt.execute(sql);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new PersistenciaException("Falha ao executar script de inicialização do banco MySQL.", e);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.setAutoCommit(autoCommitOriginal);
                }
            } catch (SQLException e) {
                System.err.println("[MySQL] Aviso ao restaurar autoCommit no bloco finally: " + e.getMessage());
            }
        }
    }

    private void inicializarMemoriaSeed() {
        memAlunos.clear();
        memProfs.clear();
        memPics.clear();
        memPranchas.clear();
    }

    @Override
    public List<Aluno> listarAlunos() throws Exception {
        tentarInicializarBancoMySql();
        String sql = "SELECT a.Id_aluno, a.nome, a.email, a.senha, COALESCE(t.codigo_turma, '3A') AS turma, " +
                     "a.status_acesso, a.NivelCognitivo, a.prancha_ativa, a.tamanho_cartao, a.modo_voz, " +
                     "a.interacoes_hoje, a.historico_recente, " +
                     "(SELECT tm.Aceite FROM Termos tm WHERE tm.idAluno = a.Id_aluno LIMIT 1) AS termo_aceite " +
                     "FROM Aluno a LEFT JOIN Turma t ON a.idTurma = t.Id_turma ORDER BY a.Id_aluno ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Aluno> lista = new ArrayList<>();
            while (rs.next()) {
                Object rawTermo = rs.getObject("termo_aceite");
                Boolean termoObj = null;
                if (rawTermo instanceof Boolean) {
                    termoObj = (Boolean) rawTermo;
                } else if (rawTermo instanceof Number) {
                    termoObj = ((Number) rawTermo).intValue() != 0;
                }
                String status = rs.getString("status_acesso");
                boolean lgpd = (termoObj != null) ? termoObj : !"Pendente".equalsIgnoreCase(status);
                lista.add(new Aluno(
                    String.valueOf(rs.getInt("Id_aluno")),
                    rs.getString("nome"),
                    rs.getString("email") != null ? rs.getString("email") : "",
                    rs.getString("senha") != null ? rs.getString("senha") : "1234",
                    rs.getString("turma"),
                    status != null ? status : "Ativo",
                    rs.getString("NivelCognitivo"),
                    lgpd,
                    rs.getString("prancha_ativa") != null ? rs.getString("prancha_ativa") : "Nenhuma",
                    rs.getString("tamanho_cartao") != null ? rs.getString("tamanho_cartao") : "Médio",
                    rs.getObject("modo_voz") == null || rs.getBoolean("modo_voz"),
                    rs.getInt("interacoes_hoje"),
                    rs.getString("historico_recente") != null ? rs.getString("historico_recente") : ""
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memAlunos);
        }
    }

    @Override
    public List<Professor> listarProfessores() throws Exception {
        tentarInicializarBancoMySql();
        String sql = "SELECT Id_professor, nome, email, senha, turma_codigo, prancha_ativa, funcao FROM Professor ORDER BY Id_professor ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Professor> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Professor(
                    String.valueOf(rs.getInt("Id_professor")),
                    rs.getString("nome"),
                    rs.getString("email"),
                    rs.getString("senha") != null ? rs.getString("senha") : "1234",
                    rs.getString("turma_codigo") != null ? rs.getString("turma_codigo") : "3A",
                    rs.getString("prancha_ativa") != null ? rs.getString("prancha_ativa") : "Aula de Ciências — Animais",
                    rs.getString("funcao")
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memProfs);
        }
    }

    @Override
    public List<Pictograma> listarPictogramas() throws Exception {
        tentarInicializarBancoMySql();
        String sql = "SELECT p.Id_pictograma, p.nome_pictograma, p.URL_pict, p.Descricao_pictograma, " +
                     "p.personalizado, COALESCE(c.nome_categoria, 'Geral') AS categoria, " +
                     "p.audio_url, p.texto_audio, " +
                     "COALESCE(NULLIF(p.prancha_nome, ''), pr.nome_prancha, '') AS prancha_resolvida, " +
                     "p.ativa, p.ordem, p.usos, p.ultimo_uso " +
                     "FROM Pictograma p " +
                     "LEFT JOIN CATEGORIA c ON p.idCATEGORIA = c.Id_categoria " +
                     "LEFT JOIN Pranchas pr ON c.idPranchas = pr.Id_prancha " +
                     "ORDER BY p.Id_pictograma ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Pictograma> lista = new ArrayList<>();
            while (rs.next()) {
                String pranchaNome = rs.getString("prancha_resolvida") != null ? rs.getString("prancha_resolvida") : "";
                String rotulo = rs.getString("nome_pictograma");
                String textoAudio = rs.getString("texto_audio");
                if (textoAudio == null || textoAudio.isBlank()) textoAudio = rotulo;
                lista.add(new Pictograma(
                    String.valueOf(rs.getInt("Id_pictograma")),
                    rotulo,
                    rs.getString("URL_pict"),
                    rs.getString("Descricao_pictograma"),
                    rs.getBoolean("personalizado"),
                    rs.getString("categoria"),
                    rs.getString("audio_url"),
                    textoAudio,
                    pranchaNome,
                    pranchaNome,
                    "",
                    rs.getBoolean("ativa"),
                    rs.getInt("ordem"),
                    rs.getInt("usos"),
                    rs.getString("ultimo_uso")
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memPics);
        }
    }

    @Override
    public List<Prancha> listarPranchas() throws Exception {
        tentarInicializarBancoMySql();
        String sql = "SELECT Id_prancha, nome_prancha, professor_email, professor_nome, turma, " +
                     "alunos_vinculados, pictograma_ids, layout, StatusPrancha, data_criacao " +
                     "FROM Pranchas ORDER BY Id_prancha ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Prancha> lista = new ArrayList<>();
            while (rs.next()) {
                List<String> alunosVinc = Prancha.parseDelimitedList(rs.getString("alunos_vinculados"));
                List<String> picIds = Prancha.parseDelimitedList(rs.getString("pictograma_ids"));
                String dataCriacao = rs.getString("data_criacao") != null ? rs.getString("data_criacao") : LocalDate.now().toString();
                lista.add(new Prancha(
                    String.valueOf(rs.getInt("Id_prancha")),
                    rs.getString("nome_prancha"),
                    rs.getString("professor_email") != null ? rs.getString("professor_email") : "",
                    rs.getString("professor_nome") != null ? rs.getString("professor_nome") : "Professor",
                    rs.getString("turma") != null ? rs.getString("turma") : "3A",
                    alunosVinc,
                    picIds,
                    rs.getString("layout") != null ? rs.getString("layout") : "4x3",
                    rs.getBoolean("StatusPrancha"),
                    dataCriacao
                ));
            }
            return lista;
        } catch (SQLException e) {
            return new ArrayList<>(memPranchas);
        }
    }

    @Override
    public void registrarInteracao(String alunoId, String nomeAluno, List<String> rotulosFalados, String prancha) throws Exception {
        if (rotulosFalados == null || rotulosFalados.isEmpty()) {
            throw new DadosInvalidosException("pictogramas", "Informe ao menos um pictograma para registrar a interação.");
        }
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        // Atualiza em memória também
        for (String rot : rotulosFalados) {
            for (Pictograma p : memPics) {
                if (p.getRotulo().equalsIgnoreCase(rot)) {
                    p.incrementarUso(nomeAluno, hora);
                }
            }
        }
        for (Aluno a : memAlunos) {
            if (a.getId().equals(alunoId) || a.getNome().equalsIgnoreCase(nomeAluno)) {
                a.registrarInteracao(String.join(", ", rotulosFalados), "Comunicação", prancha, hora);
            }
        }

        try (Connection conn = getConnection()) {
            int idAlunoNum = parseIdOrDefault(alunoId, 1);
            int idPranchaNum = buscarIdPranchaPorNome(conn, prancha);

            // 1. Registra nova Sessão ou usa a sessão recente
            int idSessao = 10;
            try (PreparedStatement psSessao = conn.prepareStatement(
                    "INSERT INTO Sessao_Uso_Prancha (idAluno, idPrancha, Data_hora_inicio, Data_hora_fim) VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 15 MINUTE))",
                    Statement.RETURN_GENERATED_KEYS)) {
                psSessao.setInt(1, idAlunoNum);
                psSessao.setInt(2, idPranchaNum);
                psSessao.executeUpdate();
                try (ResultSet keys = psSessao.getGeneratedKeys()) {
                    if (keys.next()) idSessao = keys.getInt(1);
                }
            }

            // 2. Registra cada pictograma tocado em Historico_Interacao_Cartao e atualiza usos
            for (String rotulo : rotulosFalados) {
                int idPic = buscarIdPictogramaPorRotulo(conn, rotulo);
                try (PreparedStatement psHist = conn.prepareStatement(
                        "INSERT INTO Historico_Interacao_Cartao (idSessao_Uso_Prancha, idPictograma, tipo_toque, toque_com_audio, times_toque, tempo_resposta) " +
                        "VALUES (?, ?, 'Toque Único', TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 2 SECOND))")) {
                    psHist.setInt(1, idSessao);
                    psHist.setInt(2, idPic);
                    psHist.executeUpdate();
                }
                try (PreparedStatement psUpPic = conn.prepareStatement(
                        "UPDATE Pictograma SET usos = usos + 1, ultimo_uso = ? WHERE Id_pictograma = ?")) {
                    psUpPic.setString(1, hora + " - " + nomeAluno);
                    psUpPic.setInt(2, idPic);
                    psUpPic.executeUpdate();
                }
            }

            // 3. Atualiza contador e histórico do Aluno
            String novoItem = hora + "|" + String.join(", ", rotulosFalados) + "|Comunicação|" + prancha;
            try (PreparedStatement psUpAluno = conn.prepareStatement(
                    "UPDATE Aluno SET interacoes_hoje = interacoes_hoje + 1, " +
                    "historico_recente = CASE WHEN historico_recente IS NULL OR historico_recente = '' THEN ? ELSE CONCAT(?, ';', historico_recente) END " +
                    "WHERE Id_aluno = ?")) {
                psUpAluno.setString(1, novoItem);
                psUpAluno.setString(2, novoItem);
                psUpAluno.setInt(3, idAlunoNum);
                psUpAluno.executeUpdate();
            }
        } catch (SQLException ignored) {}
    }

    @Override
    public void definirPranchaAtiva(String turma, String nomePrancha, String professorEmail, boolean ativa) throws Exception {
        for (Prancha pr : memPranchas) {
            if (pr.getNome().equalsIgnoreCase(nomePrancha)) {
                pr.setAtiva(ativa);
            }
        }
        try (Connection conn = getConnection()) {
            // Preserva todos os alunos que já estavam vinculados (tanto em Pranchas.alunos_vinculados quanto em Aluno.prancha_ativa)
            LinkedHashSet<String> alunosPreservados = new LinkedHashSet<>();
            try (PreparedStatement psRead = conn.prepareStatement("SELECT alunos_vinculados FROM Pranchas WHERE nome_prancha = ?")) {
                psRead.setString(1, nomePrancha);
                try (ResultSet rs = psRead.executeQuery()) {
                    if (rs.next()) {
                        alunosPreservados.addAll(Prancha.parseDelimitedList(rs.getString("alunos_vinculados")));
                    }
                }
            }
            try (PreparedStatement psAl = conn.prepareStatement("SELECT nome FROM Aluno WHERE LOWER(prancha_ativa) = LOWER(?)")) {
                psAl.setString(1, nomePrancha);
                try (ResultSet rs = psAl.executeQuery()) {
                    while (rs.next()) {
                        String n = rs.getString("nome");
                        if (n != null && !n.isBlank()) alunosPreservados.add(n.trim());
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Pranchas SET StatusPrancha = ?, alunos_vinculados = ? WHERE nome_prancha = ?")) {
                ps.setBoolean(1, ativa);
                ps.setString(2, String.join(";", alunosPreservados));
                ps.setString(3, nomePrancha);
                ps.executeUpdate();
            }
            int idProf = buscarIdProfessorPorEmail(conn, professorEmail);
            int idPrancha = buscarIdPranchaPorNome(conn, nomePrancha);
            if (idProf > 0 && idPrancha > 0) {
                try (PreparedStatement psInt = conn.prepareStatement(
                        "INSERT INTO Interacao (idProfessor, idPranchas, dispositivo, dataHora) VALUES (?, ?, 'Navegador Web — Painel Docente', NOW())")) {
                    psInt.setInt(1, idProf);
                    psInt.setInt(2, idPrancha);
                    psInt.executeUpdate();
                }
            }
        } catch (SQLException ignored) {}
    }

    @Override
    public void criarPranchaComPictogramas(String nomePrancha, List<String> pictogramaIds, List<String> alunosVinculados,
                                           String professorEmail, String professorNome, String turma, boolean ativar) throws Exception {
        criarPranchaComPictogramas("", nomePrancha, pictogramaIds, alunosVinculados, professorEmail, professorNome, turma, ativar);
    }

    @Override
    public void criarPranchaComPictogramas(String nomeAnterior, String nomePrancha, List<String> pictogramaIds, List<String> alunosVinculados,
                                           String professorEmail, String professorNome, String turma, boolean ativar) throws Exception {
        String chaveBusca = (nomeAnterior != null && !nomeAnterior.isBlank()) ? nomeAnterior.trim() : nomePrancha.trim();
        Prancha existente = null;
        for (Prancha pr : memPranchas) {
            if (pr.getNome().equalsIgnoreCase(chaveBusca) || pr.getNome().equalsIgnoreCase(nomePrancha)) {
                existente = pr;
                break;
            }
        }
        if (existente != null) {
            existente.setNome(nomePrancha);
            existente.setPictogramaIds(new ArrayList<>(pictogramaIds));
            existente.setAlunosVinculados(new ArrayList<>(alunosVinculados));
            existente.setAtiva(ativar);
        } else {
            memPranchas.add(new Prancha(String.valueOf(memPranchas.size() + 1), nomePrancha, professorEmail, professorNome,
                    turma, alunosVinculados, pictogramaIds, "4x3", ativar, LocalDate.now().toString()));
        }

        try (Connection conn = getConnection()) {
            String alunosStr = String.join(";", alunosVinculados);
            String picsStr = String.join(";", pictogramaIds);

            boolean atualizouExistente = false;
            if (nomeAnterior != null && !nomeAnterior.isBlank()) {
                try (PreparedStatement psUp = conn.prepareStatement(
                        "UPDATE Pranchas SET nome_prancha = ?, StatusPrancha = ?, alunos_vinculados = ?, pictograma_ids = ?, " +
                        "professor_email = ?, professor_nome = ?, turma = ? WHERE nome_prancha = ?")) {
                    psUp.setString(1, nomePrancha);
                    psUp.setBoolean(2, ativar);
                    psUp.setString(3, alunosStr);
                    psUp.setString(4, picsStr);
                    psUp.setString(5, professorEmail);
                    psUp.setString(6, professorNome);
                    psUp.setString(7, turma);
                    psUp.setString(8, nomeAnterior.trim());
                    atualizouExistente = psUp.executeUpdate() > 0;
                }
            }

            if (!atualizouExistente) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Pranchas (nome_prancha, descricao, StatusPrancha, professor_email, professor_nome, turma, alunos_vinculados, pictograma_ids, layout, data_criacao) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, '4x3', CURRENT_DATE) " +
                        "ON DUPLICATE KEY UPDATE StatusPrancha = VALUES(StatusPrancha), alunos_vinculados = VALUES(alunos_vinculados), pictograma_ids = VALUES(pictograma_ids)")) {
                    ps.setString(1, nomePrancha);
                    ps.setString(2, "Prancha pedagógica gerenciada por " + professorNome);
                    ps.setBoolean(3, ativar);
                    ps.setString(4, professorEmail);
                    ps.setString(5, professorNome);
                    ps.setString(6, turma);
                    ps.setString(7, alunosStr);
                    ps.setString(8, picsStr);
                    ps.executeUpdate();
                }
            }

            // Remove os alunos escolhidos da coluna alunos_vinculados de outras pranchas
            if (!alunosVinculados.isEmpty()) {
                try (PreparedStatement psList = conn.prepareStatement("SELECT Id_prancha, nome_prancha, alunos_vinculados FROM Pranchas WHERE nome_prancha <> ?");
                     PreparedStatement psFix = conn.prepareStatement("UPDATE Pranchas SET alunos_vinculados = ? WHERE Id_prancha = ?")) {
                    psList.setString(1, nomePrancha);
                    try (ResultSet rs = psList.executeQuery()) {
                        while (rs.next()) {
                            List<String> vinc = Prancha.parseDelimitedList(rs.getString("alunos_vinculados"));
                            boolean mudou = vinc.removeIf(n -> alunosVinculados.stream().anyMatch(esc -> esc.equalsIgnoreCase(n)));
                            if (mudou) {
                                psFix.setString(1, String.join(";", vinc));
                                psFix.setInt(2, rs.getInt("Id_prancha"));
                                psFix.executeUpdate();
                            }
                        }
                    }
                }
            }

            // Limpa prancha_ativa dos alunos que estavam nesta prancha (nome anterior ou atual) e foram desmarcados
            try (PreparedStatement psClear = conn.prepareStatement(
                    "SELECT Id_aluno, nome FROM Aluno WHERE LOWER(prancha_ativa) = LOWER(?) OR LOWER(prancha_ativa) = LOWER(?)");
                 PreparedStatement psSetNone = conn.prepareStatement("UPDATE Aluno SET prancha_ativa = 'Nenhuma' WHERE Id_aluno = ?")) {
                psClear.setString(1, nomePrancha);
                psClear.setString(2, chaveBusca);
                try (ResultSet rs = psClear.executeQuery()) {
                    while (rs.next()) {
                        String nm = rs.getString("nome");
                        boolean continua = alunosVinculados.stream().anyMatch(esc -> esc.equalsIgnoreCase(nm));
                        if (!continua) {
                            psSetNone.setInt(1, rs.getInt("Id_aluno"));
                            psSetNone.executeUpdate();
                        }
                    }
                }
            }

            // Vincula os alunos marcados à prancha atual
            for (String nomeAl : alunosVinculados) {
                try (PreparedStatement psAl = conn.prepareStatement("UPDATE Aluno SET prancha_ativa = ? WHERE nome = ?")) {
                    psAl.setString(1, nomePrancha);
                    psAl.setString(2, nomeAl);
                    psAl.executeUpdate();
                }
            }
        } catch (SQLException ignored) {}
    }

    @Override
    public void configurarAlunoPrancha(String alunoId, String pranchaDoDia, String tamanhoCartao, boolean modoVoz) throws Exception {
        for (Aluno a : memAlunos) {
            if (a.getId().equals(alunoId) || a.getNome().equalsIgnoreCase(alunoId)) {
                a.setPranchaAtiva(pranchaDoDia);
                a.setTamanhoCartao(tamanhoCartao);
                a.setModoVoz(modoVoz);
            }
        }
        try (Connection conn = getConnection()) {
            String nomeAlunoReal = alunoId;
            try (PreparedStatement psFind = conn.prepareStatement("SELECT nome FROM Aluno WHERE Id_aluno = ? OR nome = ? LIMIT 1")) {
                psFind.setInt(1, parseIdOrDefault(alunoId, -1));
                psFind.setString(2, alunoId);
                try (ResultSet rs = psFind.executeQuery()) {
                    if (rs.next() && rs.getString("nome") != null) {
                        nomeAlunoReal = rs.getString("nome");
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Aluno SET prancha_ativa = ?, tamanho_cartao = ?, modo_voz = ? WHERE Id_aluno = ? OR nome = ?")) {
                ps.setString(1, pranchaDoDia);
                ps.setString(2, tamanhoCartao);
                ps.setBoolean(3, modoVoz);
                ps.setInt(4, parseIdOrDefault(alunoId, -1));
                ps.setString(5, alunoId);
                ps.executeUpdate();
            }

            // Sincroniza Pranchas.alunos_vinculados para preservar o vínculo mesmo quando a prancha ficar inativa
            final String nomeAlFinal = nomeAlunoReal;
            try (PreparedStatement psPr = conn.prepareStatement("SELECT Id_prancha, nome_prancha, alunos_vinculados FROM Pranchas");
                 PreparedStatement psUp = conn.prepareStatement("UPDATE Pranchas SET alunos_vinculados = ? WHERE Id_prancha = ?")) {
                try (ResultSet rs = psPr.executeQuery()) {
                    while (rs.next()) {
                        int idPr = rs.getInt("Id_prancha");
                        String nmPr = rs.getString("nome_prancha");
                        List<String> vinc = Prancha.parseDelimitedList(rs.getString("alunos_vinculados"));
                        boolean eraDest = pranchaDoDia != null && !"Nenhuma".equalsIgnoreCase(pranchaDoDia)
                                && nmPr != null && nmPr.equalsIgnoreCase(pranchaDoDia);
                        boolean tinha = vinc.stream().anyMatch(n -> n.equalsIgnoreCase(nomeAlFinal));
                        boolean mudou = false;
                        if (eraDest && !tinha) {
                            vinc.add(nomeAlFinal);
                            mudou = true;
                        } else if (!eraDest && tinha) {
                            vinc.removeIf(n -> n.equalsIgnoreCase(nomeAlFinal));
                            mudou = true;
                        }
                        if (mudou) {
                            psUp.setString(1, String.join(";", vinc));
                            psUp.setInt(2, idPr);
                            psUp.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException ignored) {}
    }

    @Override
    public Pictograma criarPictograma(String rotulo, String imagemUrl, String textoDescritivo, String categoria, String prancha, boolean ativa) throws Exception {
        String newId = String.valueOf(memPics.size() + 1);
        Pictograma novo = new Pictograma(newId, rotulo, imagemUrl, textoDescritivo,
                imagemUrl != null && !imagemUrl.isBlank(), categoria, "", rotulo, prancha, prancha, "", ativa, memPics.size() + 1, 0, "");
        memPics.add(novo);

        try (Connection conn = getConnection()) {
            int idCat = buscarOuCriarCategoria(conn, categoria);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Pictograma (nome_pictograma, Descricao_pictograma, URL_pict, DataCadastro, idCATEGORIA, personalizado, texto_audio, prancha_nome, ativa, ordem, usos, ultimo_uso) " +
                    "VALUES (?, ?, ?, NOW(), ?, ?, ?, ?, ?, ?, 0, '')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, rotulo);
                ps.setString(2, (textoDescritivo == null || textoDescritivo.isBlank()) ? rotulo : textoDescritivo);
                ps.setString(3, imagemUrl != null ? imagemUrl : "");
                ps.setInt(4, idCat);
                ps.setBoolean(5, imagemUrl != null && !imagemUrl.isBlank());
                ps.setString(6, rotulo);
                ps.setString(7, prancha != null ? prancha : "");
                ps.setBoolean(8, ativa);
                ps.setInt(9, memPics.size());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        novo.setId(String.valueOf(keys.getInt(1)));
                    }
                }
            }
        } catch (SQLException ignored) {}
        return novo;
    }

    @Override
    public Aluno criarOuAtualizarAluno(String id, String nome, String email, String senha, String turma, String status, String perfil, boolean lgpd, String prancha, String tamanhoCartao, boolean modoVoz) throws Exception {
        Aluno target = null;
        for (Aluno a : memAlunos) {
            if ((id != null && !id.isBlank() && a.getId().equals(id)) || a.getNome().equalsIgnoreCase(nome)) {
                target = a;
                break;
            }
        }
        if (target != null) {
            target.setStatus(status);
            target.setPerfil(perfil);
            target.setTermoLgpd(lgpd);
            target.setPranchaAtiva(prancha);
            target.setTamanhoCartao(tamanhoCartao);
            target.setModoVoz(modoVoz);
        } else {
            String novoId = String.valueOf(memAlunos.size() + 1);
            target = new Aluno(novoId, nome, email, senha, turma, status, perfil, lgpd, prancha, tamanhoCartao, modoVoz, 0, "");
            memAlunos.add(target);
        }

        try (Connection conn = getConnection()) {
            int idTurma = buscarIdTurmaPorCodigo(conn, turma);
            int idAlunoNum = parseIdOrDefault(id, -1);
            if (idAlunoNum > 0) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Aluno SET nome = ?, NivelCognitivo = ?, status_acesso = ?, prancha_ativa = ?, tamanho_cartao = ?, modo_voz = ? WHERE Id_aluno = ?")) {
                    ps.setString(1, nome);
                    ps.setString(2, perfil);
                    ps.setString(3, status);
                    ps.setString(4, prancha);
                    ps.setString(5, tamanhoCartao);
                    ps.setBoolean(6, modoVoz);
                    ps.setInt(7, idAlunoNum);
                    ps.executeUpdate();
                }
                try (PreparedStatement psTermo = conn.prepareStatement(
                        "UPDATE Termos SET Aceite = ?, dataAceite = CASE WHEN ? THEN NOW() ELSE NULL END WHERE idAluno = ?")) {
                    psTermo.setBoolean(1, lgpd);
                    psTermo.setBoolean(2, lgpd);
                    psTermo.setInt(3, idAlunoNum);
                    psTermo.executeUpdate();
                }
            } else {
                String matricula = "ALU-2026-01" + String.format("%02d", memAlunos.size() + 10);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Aluno (nome, matricula, NivelCognitivo, idTurma, email, senha, status_acesso, prancha_ativa, tamanho_cartao, modo_voz, interacoes_hoje, historico_recente) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, '')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nome);
                    ps.setString(2, matricula);
                    ps.setString(3, perfil);
                    ps.setInt(4, idTurma);
                    ps.setString(5, email);
                    ps.setString(6, senha);
                    ps.setString(7, status);
                    ps.setString(8, prancha);
                    ps.setString(9, tamanhoCartao);
                    ps.setBoolean(10, modoVoz);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int gerado = keys.getInt(1);
                            target.setId(String.valueOf(gerado));
                            try (PreparedStatement psTermo = conn.prepareStatement(
                                    "INSERT INTO Termos (idResponsavel, idAluno, Aceite, dataAceite, VersaoTermos) VALUES (1, ?, ?, ?, 'v2.1-LGPD')")) {
                                psTermo.setInt(1, gerado);
                                psTermo.setBoolean(2, lgpd);
                                psTermo.setTimestamp(3, lgpd ? Timestamp.valueOf(LocalDateTime.now()) : null);
                                psTermo.executeUpdate();
                            }
                        }
                    }
                }
            }
        } catch (SQLException ignored) {}
        return target;
    }

    // ============================================================================
    // EXECUÇÃO DAS 20 CONSULTAS SQL (CONEXÃO DIRETA MYSQL + FALLBACK EM MEMÓRIA)
    // ============================================================================

    @Override
    public String listarConsultasSqlJson() throws Exception {
        tentarInicializarBancoMySql();
        boolean mysqlOnline = false;
        StringBuilder sb = new StringBuilder();
        sb.append("{\"ok\":true,");

        try (Connection conn = getConnection()) {
            mysqlOnline = true;
            sb.append("\"modoConexao\":\"MySQL Online (localhost:3306 / csa_db)\",\"mysqlOnline\":true,\"consultas\":[");
            for (int i = 0; i < CONSULTAS.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(executarConsultaNoMySql(conn, CONSULTAS.get(i)));
            }
            sb.append("]}");
            return sb.toString();
        } catch (SQLException e) {
            sb.append("\"modoConexao\":\"Espelho MySQL (Inicie o MySQL na porta 3306 para conexão JDBC direta)\",\"mysqlOnline\":false,\"consultas\":[");
            for (int i = 0; i < CONSULTAS.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(executarConsultaFallback(CONSULTAS.get(i)));
            }
            sb.append("]}");
            return sb.toString();
        }
    }

    @Override
    public String executarConsultaSqlJson(int idConsulta) throws Exception {
        ConsultaSqlDef def = CONSULTAS.stream()
                .filter(c -> c.id == idConsulta)
                .findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Consulta SQL", String.valueOf(idConsulta)));
        try (Connection conn = getConnection()) {
            return "{\"ok\":true,\"mysqlOnline\":true,\"consulta\":" + executarConsultaNoMySql(conn, def) + "}";
        } catch (SQLException e) {
            return "{\"ok\":true,\"mysqlOnline\":false,\"consulta\":" + executarConsultaFallback(def) + "}";
        }
    }

    private String executarConsultaNoMySql(Connection conn, ConsultaSqlDef def) {
        List<String> colunas = new ArrayList<>();
        List<List<String>> linhas = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(def.sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            for (int c = 1; c <= colCount; c++) {
                colunas.add(meta.getColumnLabel(c));
            }
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                for (int c = 1; c <= colCount; c++) {
                    Object val = rs.getObject(c);
                    if (val == null) {
                        row.add("NULL");
                    } else if (val instanceof Boolean) {
                        row.add(((Boolean) val) ? "TRUE" : "FALSE");
                    } else {
                        row.add(String.valueOf(val));
                    }
                }
                linhas.add(row);
            }
        } catch (SQLException e) {
            return executarConsultaFallback(def);
        }
        return serializarResultadoConsulta(def, colunas, linhas);
    }

    private String executarConsultaFallback(ConsultaSqlDef def) {
        List<String> cols = Collections.singletonList("Resultado");
        List<List<String>> rows = new ArrayList<>();
        return serializarResultadoConsulta(def, cols, rows);
    }

    private String serializarResultadoConsulta(ConsultaSqlDef def, List<String> colunas, List<List<String>> linhas) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(def.id).append(",");
        sb.append("\"titulo\":\"").append(NotionCsaRepository.escapeJson(def.titulo)).append("\",");
        sb.append("\"categoria\":\"").append(NotionCsaRepository.escapeJson(def.categoria)).append("\",");
        sb.append("\"sql\":\"").append(NotionCsaRepository.escapeJson(def.sql)).append("\",");
        sb.append("\"colunas\":[");
        for (int i = 0; i < colunas.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(NotionCsaRepository.escapeJson(colunas.get(i))).append("\"");
        }
        sb.append("],\"linhas\":[");
        for (int r = 0; r < linhas.size(); r++) {
            if (r > 0) sb.append(",");
            sb.append("[");
            List<String> row = linhas.get(r);
            for (int c = 0; c < row.size(); c++) {
                if (c > 0) sb.append(",");
                sb.append("\"").append(NotionCsaRepository.escapeJson(row.get(c))).append("\"");
            }
            sb.append("]");
        }
        sb.append("]}");
        return sb.toString();
    }

    // ============================================================================
    // MÉTODOS AUXILIARES DE BUSCA DE CHAVES ESTRANGEIRAS NO MYSQL
    // ============================================================================

    private int parseIdOrDefault(String raw, int def) {
        if (raw == null || raw.isBlank()) return def;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private int buscarIdPranchaPorNome(Connection conn, String nomePrancha) {
        if (nomePrancha == null || nomePrancha.isBlank()) return 1;
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_prancha FROM Pranchas WHERE nome_prancha = ? LIMIT 1")) {
            ps.setString(1, nomePrancha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {}
        return 1;
    }

    private int buscarIdPictogramaPorRotulo(Connection conn, String rotulo) {
        if (rotulo == null || rotulo.isBlank()) return 1;
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_pictograma FROM Pictograma WHERE nome_pictograma = ? LIMIT 1")) {
            ps.setString(1, rotulo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {}
        return 1;
    }

    private int buscarIdProfessorPorEmail(Connection conn, String email) {
        if (email == null || email.isBlank()) return 1;
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_professor FROM Professor WHERE email = ? LIMIT 1")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {}
        return 1;
    }

    private int buscarIdTurmaPorCodigo(Connection conn, String codigoTurma) {
        if (codigoTurma == null || codigoTurma.isBlank()) return 1;
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_turma FROM Turma WHERE codigo_turma = ? LIMIT 1")) {
            ps.setString(1, codigoTurma);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {}
        return 1;
    }

    private int buscarOuCriarCategoria(Connection conn, String nomeCategoria) {
        String cat = (nomeCategoria == null || nomeCategoria.isBlank()) ? "Necessidade" : nomeCategoria;
        try (PreparedStatement ps = conn.prepareStatement("SELECT Id_categoria FROM CATEGORIA WHERE nome_categoria = ? LIMIT 1")) {
            ps.setString(1, cat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ignored) {}
        try (PreparedStatement psIns = conn.prepareStatement(
                "INSERT INTO CATEGORIA (nome_categoria, URL_icone, idPranchas) VALUES (?, '', 1)",
                Statement.RETURN_GENERATED_KEYS)) {
            psIns.setString(1, cat);
            psIns.executeUpdate();
            try (ResultSet keys = psIns.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException ignored) {}
        return 1;
    }
}
