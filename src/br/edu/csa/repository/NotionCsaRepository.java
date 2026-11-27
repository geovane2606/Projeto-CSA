package br.edu.csa.repository;

import br.edu.csa.model.Aluno;
import br.edu.csa.model.Pictograma;
import br.edu.csa.model.Prancha;
import br.edu.csa.model.Professor;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementação POO de CsaRepository integrada à API do Notion com todas as tabelas do Diagrama de Classes.
 */
public class NotionCsaRepository implements CsaRepository {

    public static final String DB_ALUNOS = "e9058aa2-778f-43b6-bfde-ac5ea36591bd";
    public static final String DB_PROFS = "457f21fa-e517-4fec-a2c7-56876b99a6e9";
    public static final String DB_PICTOGRAMAS = "f9799f0f-94cc-479b-9c03-a601ceebcc30";

    // Novas tabelas criadas no Notion alinhadas ao Diagrama de Classes de Projeto
    public static final String DB_PRANCHAS = "40ae0a59-36ce-8135-9346-c333c5444114";
    public static final String DB_ITENS_PRANCHA = "40ae0a59-36ce-81f1-aa26-ef0e6ce07b57";
    public static final String DB_INTERACOES = "40ae0a59-36ce-8167-9fae-ced33569c58e";
    public static final String DB_RESPONSAVEIS = "40ae0a59-36ce-8136-88b9-f8e02f94f733";
    public static final String DB_TERMOS = "40ae0a59-36ce-812c-82dd-ef4aab41e23c";
    public static final String DB_CATEGORIAS = "40ae0a59-36ce-8191-b382-fcc51d4e7da4";
    public static final String DB_ARQUIVOS = "40ae0a59-36ce-811d-b9e6-f9596176bd36";
    public static final String DB_USUARIOS = "40ae0a59-36ce-8143-80a3-e67620c05bd8";

    private final String apiKey;
    private final HttpClient http;

    private List<Aluno> cacheAlunos = new ArrayList<>();
    private List<Professor> cacheProfs = new ArrayList<>();
    private List<Pictograma> cachePictogramas = new ArrayList<>();
    private List<Prancha> cachePranchas = new ArrayList<>();

    public NotionCsaRepository(String apiKey) {
        this.apiKey = apiKey;
        this.http = HttpClient.newHttpClient();
    }

    private String requestApi(String endpoint, String method, String jsonBody) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create("https://api.notion.com/v1" + endpoint))
                .header("Authorization", "Bearer " + apiKey)
                .header("Notion-Version", "2022-06-28")
                .header("Content-Type", "application/json");

        if ("POST".equalsIgnoreCase(method)) {
            b.POST(HttpRequest.BodyPublishers.ofString(jsonBody != null ? jsonBody : "{}", StandardCharsets.UTF_8));
        } else if ("PATCH".equalsIgnoreCase(method)) {
            b.method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody != null ? jsonBody : "{}", StandardCharsets.UTF_8));
        } else {
            b.GET();
        }
        HttpResponse<String> res = http.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return res.body();
    }

    @Override
    public List<Aluno> listarAlunos() throws Exception {
        String raw = requestApi("/databases/" + DB_ALUNOS + "/query", "POST", "{}");
        List<String> pages = splitResultsPages(raw);
        List<Aluno> lista = new ArrayList<>();
        for (String p : pages) {
            String id = extractPageId(p);
            String nome = extractPropPlainText(p, "Nome");
            if (nome.isEmpty()) continue;
            String email = extractEmailProp(p, "Email");
            if (email.isEmpty()) {
                email = nome.toLowerCase().replaceAll("[^a-z0-9]+", ".") + "@escola.edu.br";
            }
            String senha = extractPropPlainText(p, "Senha");
            String turma = extractPropPlainText(p, "Turma");
            if (turma.isEmpty()) turma = "3A";
            String status = extractSelectName(p, "Status");
            if (status.isEmpty()) status = "Ativo";
            String perfil = extractPropPlainText(p, "Perfil");
            if (perfil.isEmpty()) perfil = "TEA";
            boolean lgpd = extractCheckbox(p, "Termo LGPD", !"Pendente".equalsIgnoreCase(status));
            String prancha = extractPropPlainText(p, "Prancha Ativa");
            if (prancha.isEmpty()) prancha = "Nenhuma";
            String tamanhoCartao = extractSelectName(p, "Tamanho Cartao");
            if (tamanhoCartao.isEmpty()) tamanhoCartao = "Médio";
            boolean modoVoz = extractCheckbox(p, "Modo Voz", true);
            int interacoes = extractNumber(p, "Interacoes Hoje", 0);
            String historico = extractPropPlainText(p, "Historico");

            lista.add(new Aluno(id, nome, email, senha, turma, status, perfil, lgpd, prancha, tamanhoCartao, modoVoz, interacoes, historico));
        }
        this.cacheAlunos = lista;
        return lista;
    }

    @Override
    public List<Professor> listarProfessores() throws Exception {
        String raw = requestApi("/databases/" + DB_PROFS + "/query", "POST", "{}");
        List<String> pages = splitResultsPages(raw);
        List<Professor> lista = new ArrayList<>();
        for (String p : pages) {
            String id = extractPageId(p);
            String nome = extractPropPlainText(p, "Nome");
            if (nome.isEmpty()) continue;
            String email = extractEmailProp(p, "Email");
            String senha = extractPropPlainText(p, "Senha");
            String turma = extractPropPlainText(p, "Turma");
            String prancha = extractPropPlainText(p, "Prancha Ativa");
            if (prancha.isEmpty()) prancha = "Nenhuma";
            String cargo = extractPropPlainText(p, "Cargo");
            if (cargo.isEmpty()) cargo = "Professor - Ensino Fundamental I";

            lista.add(new Professor(id, nome, email, senha, turma, prancha, cargo));
        }
        this.cacheProfs = lista;
        return lista;
    }

    @Override
    public List<Pictograma> listarPictogramas() throws Exception {
        String raw = requestApi("/databases/" + DB_PICTOGRAMAS + "/query", "POST", "{}");
        List<String> pages = splitResultsPages(raw);
        List<Pictograma> lista = new ArrayList<>();
        for (String p : pages) {
            String id = extractPageId(p);
            String rotulo = extractPropPlainText(p, "Rótulo");
            String imagemUrl = extractFileUrl(p, "Imagem");
            String textoDesc = extractPropPlainText(p, "Texto Descritivo");
            if (textoDesc.isEmpty()) textoDesc = rotulo;
            boolean personalizado = extractCheckbox(p, "Personalizado", !imagemUrl.isEmpty());
            String cat = extractSelectName(p, "Categoria");
            if (cat.isEmpty()) cat = "Necessidade";
            String audioUrl = extractFileUrl(p, "Áudio");
            String textoAudio = extractPropPlainText(p, "Texto do Áudio");
            if (textoAudio.isEmpty()) textoAudio = rotulo;
            String prancha = extractSelectName(p, "Prancha");
            String pranchas = extractPropPlainText(p, "Pranchas");
            if (pranchas.isEmpty()) pranchas = prancha;
            if (prancha.isEmpty() && !pranchas.isEmpty()) {
                prancha = pranchas.split(";")[0].trim();
            }
            String alunosVinc = extractPropPlainText(p, "Alunos Vinculados");
            boolean ativa = extractCheckbox(p, "Ativa", false);
            int ordem = extractNumber(p, "Ordem na Grade", 1);
            int usos = extractNumber(p, "Usos", 0);
            String ultimoUso = extractPropPlainText(p, "Ultimo Uso");

            lista.add(new Pictograma(id, rotulo, imagemUrl, textoDesc, personalizado, cat, audioUrl, textoAudio, prancha, pranchas, alunosVinc, ativa, ordem, usos, ultimoUso));
        }
        lista.sort(Comparator.comparingInt(Pictograma::getOrdem));
        this.cachePictogramas = lista;
        return lista;
    }

    @Override
    public List<Prancha> listarPranchas() throws Exception {
        String raw = requestApi("/databases/" + DB_PRANCHAS + "/query", "POST", "{}");
        List<String> pages = splitResultsPages(raw);
        List<Prancha> lista = new ArrayList<>();
        for (String p : pages) {
            String id = extractPageId(p);
            String nome = extractPropPlainText(p, "Nome");
            if (nome.isEmpty()) continue;
            String profEmail = extractPropPlainText(p, "Professor Email");
            String profNome = extractPropPlainText(p, "Professor Nome");
            String turma = extractPropPlainText(p, "Turma");
            String alunosRaw = extractPropPlainText(p, "Alunos Vinculados");
            String picsRaw = extractPropPlainText(p, "Pictogramas");
            String layout = extractSelectName(p, "Layout");
            boolean ativa = extractCheckbox(p, "Ativa", false);
            String dataCriacao = extractPropPlainText(p, "Data Criacao");

            List<String> alunosVinc = Prancha.parseDelimitedList(alunosRaw);
            List<String> picIds = Prancha.parseDelimitedList(picsRaw);

            lista.add(new Prancha(id, nome, profEmail, profNome, turma, alunosVinc, picIds, layout, ativa, dataCriacao));
        }
        this.cachePranchas = lista;
        return lista;
    }

    @Override
    public void criarPranchaComPictogramas(String nomePrancha, List<String> pictogramaIds, List<String> alunosVinculados, String professorEmail, String professorNome, String turma, boolean ativar) throws Exception {
        listarPranchas();
        listarPictogramas();
        listarAlunos();
        listarProfessores();

        List<String> alunosLimpos = new ArrayList<>();
        if (alunosVinculados != null) {
            for (String al : alunosVinculados) {
                if (al != null && !al.isBlank() && !"Nenhum".equalsIgnoreCase(al.trim()) && !"Nenhuma".equalsIgnoreCase(al.trim())) {
                    String t = al.trim();
                    if (!alunosLimpos.contains(t)) {
                        alunosLimpos.add(t);
                    }
                }
            }
        }

        String alunosStr = String.join(";", alunosLimpos);
        String picsStr = pictogramaIds != null ? String.join(";", pictogramaIds) : "";
        String profEmailEfetivo = (professorEmail != null && !professorEmail.isBlank()) ? professorEmail.trim() : "professor@escola.edu.br";
        String profNomeEfetivo = (professorNome != null && !professorNome.isBlank()) ? professorNome.trim() : "Professor";
        String turmaEfetiva = (turma != null && !turma.isBlank()) ? turma.trim() : "3A";
        String hoje = LocalDate.now().toString();

        // 1. Cria ou atualiza na tabela Pranchas - CSA (DB_PRANCHAS)
        Prancha existente = null;
        for (Prancha pr : cachePranchas) {
            if (pr.getNome().equalsIgnoreCase(nomePrancha) &&
                (pr.getProfessorEmail().isEmpty() || pr.getProfessorEmail().equalsIgnoreCase(profEmailEfetivo))) {
                existente = pr;
                break;
            }
        }

        String pranchaProps = String.format(
            "\"Nome\":{\"title\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Professor Email\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Professor Nome\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Turma\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Alunos Vinculados\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Pictogramas\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Layout\":{\"select\":{\"name\":\"4x3\"}}," +
            "\"Ativa\":{\"checkbox\":%s}," +
            "\"Data Criacao\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}",
            escapeJson(nomePrancha),
            escapeJson(profEmailEfetivo),
            escapeJson(profNomeEfetivo),
            escapeJson(turmaEfetiva),
            escapeJson(alunosStr),
            escapeJson(picsStr),
            ativar ? "true" : "false",
            escapeJson(hoje)
        );

        if (existente != null && !existente.getId().isBlank()) {
            requestApi("/pages/" + existente.getId(), "PATCH", "{\"properties\":{" + pranchaProps + "}}");
            existente.setAlunosVinculados(alunosLimpos);
            existente.setPictogramaIds(pictogramaIds != null ? pictogramaIds : new ArrayList<>());
            existente.setAtiva(ativar);
        } else {
            String res = requestApi("/pages", "POST", "{\"parent\":{\"database_id\":\"" + DB_PRANCHAS + "\"},\"properties\":{" + pranchaProps + "}}");
            String novoId = extractPageId(res);
            Prancha nova = new Prancha(novoId, nomePrancha, profEmailEfetivo, profNomeEfetivo, turmaEfetiva, alunosLimpos, pictogramaIds, "4x3", ativar, hoje);
            cachePranchas.add(nova);

            // Registra os itens na tabela ItensPrancha - CSA (DB_ITENS_PRANCHA)
            if (pictogramaIds != null) {
                int ordem = 1;
                for (String pid : pictogramaIds) {
                    Pictograma picObj = cachePictogramas.stream()
                            .filter(p -> p.getId().equals(pid) || p.getRotulo().equalsIgnoreCase(pid))
                            .findFirst().orElse(null);
                    String rot = picObj != null ? picObj.getRotulo() : pid;
                    String realId = picObj != null ? picObj.getId() : pid;
                    String itemBody = String.format(
                        "{\"parent\":{\"database_id\":\"%s\"},\"properties\":{" +
                        "\"Item\":{\"title\":[{\"text\":{\"content\":\"%s\"}}]}," +
                        "\"Prancha\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                        "\"Pictograma Id\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                        "\"Pictograma Rotulo\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                        "\"Posicao Grade\":{\"number\":%d}," +
                        "\"Tamanho\":{\"number\":1}," +
                        "\"Ordem\":{\"number\":%d}" +
                        "}}",
                        DB_ITENS_PRANCHA,
                        escapeJson(nomePrancha + " - " + rot),
                        escapeJson(nomePrancha),
                        escapeJson(realId),
                        escapeJson(rot),
                        ordem,
                        ordem
                    );
                    requestApi("/pages", "POST", itemBody);
                    ordem++;
                }
            }
        }

        // 2. Se um aluno foi vinculado a esta prancha, remove ele de outras pranchas que o tinham como vinculado
        for (Prancha outra : cachePranchas) {
            if (!outra.getNome().equalsIgnoreCase(nomePrancha)) {
                List<String> vincOutra = new ArrayList<>(outra.getAlunosVinculados());
                boolean mudou = vincOutra.removeIf(nomeVinc ->
                        alunosLimpos.stream().anyMatch(al -> al.equalsIgnoreCase(nomeVinc)));
                if (mudou) {
                    outra.setAlunosVinculados(vincOutra);
                    String bodyOutra = String.format(
                        "{\"properties\":{\"Alunos Vinculados\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}}}",
                        escapeJson(outra.getAlunosVinculadosStr())
                    );
                    requestApi("/pages/" + outra.getId(), "PATCH", bodyOutra);
                }
            }
        }

        // 3. Atualiza os alunos: vincula APENAS os alunos marcados (alunosLimpos).
        // Os alunos que não foram marcados NÃO recebem a prancha (e só limpam se antes usavam esta mesma prancha).
        for (Aluno a : cacheAlunos) {
            boolean marcado = alunosLimpos.stream().anyMatch(v ->
                    v.equalsIgnoreCase(a.getNome()) || v.equalsIgnoreCase(a.getId()));

            if (marcado) {
                if (!nomePrancha.equals(a.getPranchaAtiva())) {
                    a.setPranchaAtiva(nomePrancha);
                }
                String body = String.format(
                    "{\"properties\":{\"Prancha Ativa\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}}}",
                    escapeJson(nomePrancha)
                );
                requestApi("/pages/" + a.getId(), "PATCH", body);
            } else if (nomePrancha.equalsIgnoreCase(a.getPranchaAtiva())) {
                a.setPranchaAtiva("Nenhuma");
                String body = "{\"properties\":{\"Prancha Ativa\":{\"rich_text\":[{\"text\":{\"content\":\"Nenhuma\"}}]}}}";
                requestApi("/pages/" + a.getId(), "PATCH", body);
            }
        }

        // 4. Atualiza referência auxiliar nos pictogramas selecionados
        for (Pictograma pic : cachePictogramas) {
            boolean selecionado = pictogramaIds != null && (pictogramaIds.contains(pic.getId()) || pictogramaIds.contains(pic.getRotulo()));
            Set<String> listaPranchas = new LinkedHashSet<>();
            if (pic.getPranchas() != null && !pic.getPranchas().isBlank()) {
                for (String b : pic.getPranchas().split(";")) {
                    if (!b.trim().isEmpty() && !"Nenhuma".equalsIgnoreCase(b.trim())) {
                        listaPranchas.add(b.trim());
                    }
                }
            }
            if (selecionado) {
                listaPranchas.add(nomePrancha);
                String novasPranchas = String.join(";", listaPranchas);
                pic.setPrancha(nomePrancha);
                pic.setPranchas(novasPranchas);
                pic.setAlunosVinculados(alunosStr);
                pic.setAtiva(ativar);
                String body = String.format(
                    "{\"properties\":{" +
                    "\"Prancha\":{\"select\":{\"name\":\"%s\"}}," +
                    "\"Pranchas\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                    "\"Alunos Vinculados\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                    "\"Ativa\":{\"checkbox\":%s}" +
                    "}}",
                    escapeJson(nomePrancha), escapeJson(novasPranchas),
                    escapeJson(alunosStr), ativar ? "true" : "false"
                );
                requestApi("/pages/" + pic.getId(), "PATCH", body);
            }
        }
    }

    @Override
    public void configurarAlunoPrancha(String alunoId, String pranchaDoDia, String tamanhoCartao, boolean modoVoz) throws Exception {
        listarAlunos();
        listarPranchas();
        Aluno alunoAlvo = null;
        String pranchaEfetiva = (pranchaDoDia == null || pranchaDoDia.isBlank()) ? "Nenhuma" : pranchaDoDia.trim();

        for (Aluno a : cacheAlunos) {
            if (a.getId().equals(alunoId) || a.getNome().equalsIgnoreCase(alunoId)) {
                alunoAlvo = a;
                a.setPranchaAtiva(pranchaEfetiva);
                a.setTamanhoCartao(tamanhoCartao);
                a.setModoVoz(modoVoz);
                String body = String.format(
                    "{\"properties\":{" +
                    "\"Prancha Ativa\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                    "\"Tamanho Cartao\":{\"select\":{\"name\":\"%s\"}}," +
                    "\"Modo Voz\":{\"checkbox\":%s}" +
                    "}}",
                    escapeJson(pranchaEfetiva), escapeJson(tamanhoCartao), modoVoz ? "true" : "false"
                );
                requestApi("/pages/" + a.getId(), "PATCH", body);
                break;
            }
        }

        // Sincroniza a tabela Pranchas - CSA: adiciona o aluno na prancha escolhida (mantendo os demais alunos que já a usam)
        // e remove o aluno de outras pranchas que ele usava anteriormente
        if (alunoAlvo != null) {
            String nomeAluno = alunoAlvo.getNome();
            for (Prancha pr : cachePranchas) {
                List<String> vinculados = new ArrayList<>(pr.getAlunosVinculados());
                boolean jaContem = vinculados.stream().anyMatch(n -> n.equalsIgnoreCase(nomeAluno));

                if (!"Nenhuma".equalsIgnoreCase(pranchaEfetiva) && pr.getNome().equalsIgnoreCase(pranchaEfetiva)) {
                    if (!jaContem) {
                        vinculados.add(nomeAluno);
                        pr.setAlunosVinculados(vinculados);
                        String body = String.format(
                            "{\"properties\":{\"Alunos Vinculados\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}}}",
                            escapeJson(pr.getAlunosVinculadosStr())
                        );
                        requestApi("/pages/" + pr.getId(), "PATCH", body);
                    }
                } else if (jaContem) {
                    vinculados.removeIf(n -> n.equalsIgnoreCase(nomeAluno));
                    pr.setAlunosVinculados(vinculados);
                    String body = String.format(
                        "{\"properties\":{\"Alunos Vinculados\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}}}",
                        escapeJson(pr.getAlunosVinculadosStr())
                    );
                    requestApi("/pages/" + pr.getId(), "PATCH", body);
                }
            }
        }
    }

    @Override
    public void registrarInteracao(String alunoId, String nomeAluno, List<String> rotulosFalados, String prancha) throws Exception {
        if (cachePictogramas.isEmpty()) listarPictogramas();
        if (cacheAlunos.isEmpty()) listarAlunos();

        String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String dataHora = LocalDate.now() + " " + hora;
        String ultimaCat = "Necessidade";
        String frase = String.join(", ", rotulosFalados);

        // 1. Grava registro na nova tabela Interacoes - CSA (DB_INTERACOES)
        String intBody = String.format(
            "{\"parent\":{\"database_id\":\"%s\"},\"properties\":{" +
            "\"Resumo\":{\"title\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Data Hora\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Ordem na Sequencia\":{\"number\":1}," +
            "\"Aluno Id\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Aluno Nome\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Prancha\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Pictogramas\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}" +
            "}}",
            DB_INTERACOES,
            escapeJson(nomeAluno + " - " + frase),
            escapeJson(dataHora),
            escapeJson(alunoId != null ? alunoId : ""),
            escapeJson(nomeAluno != null ? nomeAluno : "Aluno"),
            escapeJson(prancha != null ? prancha : ""),
            escapeJson(frase)
        );
        requestApi("/pages", "POST", intBody);

        // 2. Atualiza contadores de Pictogramas e Alunos
        for (String rotulo : rotulosFalados) {
            for (Pictograma pic : cachePictogramas) {
                if (pic.getRotulo().equalsIgnoreCase(rotulo.trim())) {
                    pic.incrementarUso(nomeAluno, hora);
                    ultimaCat = pic.getCategoria();
                    String patchPic = String.format(
                        "{\"properties\":{\"Usos\":{\"number\":%d},\"Ultimo Uso\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}}}",
                        pic.getUsos(), escapeJson(pic.getUltimoUso())
                    );
                    requestApi("/pages/" + pic.getId(), "PATCH", patchPic);
                    break;
                }
            }
        }

        for (Aluno a : cacheAlunos) {
            if (a.getId().equals(alunoId) || a.getNome().equalsIgnoreCase(nomeAluno)) {
                a.registrarInteracao(frase, ultimaCat, prancha, hora);
                String patchAluno = String.format(
                    "{\"properties\":{\"Interacoes Hoje\":{\"number\":%d},\"Historico\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}}}",
                    a.getInteracoesHoje(), escapeJson(a.getHistorico())
                );
                requestApi("/pages/" + a.getId(), "PATCH", patchAluno);
                break;
            }
        }
    }

    @Override
    public void definirPranchaAtiva(String turma, String nomePrancha, String professorEmail, boolean ativa) throws Exception {
        listarPranchas();
        listarPictogramas();
        listarProfessores();

        String pranchaEfetiva = ativa ? nomePrancha : "Nenhuma";

        // 1. Atualiza na tabela Pranchas - CSA
        for (Prancha pr : cachePranchas) {
            if (pr.getNome().equalsIgnoreCase(nomePrancha) &&
                (professorEmail == null || professorEmail.isBlank() || pr.getProfessorEmail().isEmpty() || pr.getProfessorEmail().equalsIgnoreCase(professorEmail))) {
                pr.setAtiva(ativa);
                String body = String.format("{\"properties\":{\"Ativa\":{\"checkbox\":%s}}}", ativa ? "true" : "false");
                requestApi("/pages/" + pr.getId(), "PATCH", body);
            }
        }

        // 2. Atualiza em Pictogramas - CSA
        for (Pictograma pic : cachePictogramas) {
            String rawBoards = (pic.getPranchas() != null && !pic.getPranchas().isBlank()) ? pic.getPranchas() : pic.getPrancha();
            List<String> bList = Arrays.asList((rawBoards != null ? rawBoards : "").split(";"));
            boolean pertence = bList.stream().anyMatch(b -> b.trim().equalsIgnoreCase(nomePrancha));
            if (pertence) {
                pic.setAtiva(ativa);
                String body = String.format("{\"properties\":{\"Ativa\":{\"checkbox\":%s}}}", ativa ? "true" : "false");
                requestApi("/pages/" + pic.getId(), "PATCH", body);
            }
        }

        // 3. Atualiza apenas o professor dono da prancha (ou da turma)
        for (Professor p : cacheProfs) {
            boolean mesmoProf = (professorEmail != null && !professorEmail.isBlank())
                    ? p.getEmail().equalsIgnoreCase(professorEmail)
                    : (turma == null || turma.isEmpty() || p.getTurma().equalsIgnoreCase(turma));
            if (mesmoProf) {
                if (ativa || nomePrancha.equalsIgnoreCase(p.getPranchaAtiva()) || "Nenhuma".equalsIgnoreCase(p.getPranchaAtiva())) {
                    p.setPranchaAtiva(pranchaEfetiva);
                    String body = String.format("{\"properties\":{\"Prancha Ativa\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}}}", escapeJson(pranchaEfetiva));
                    requestApi("/pages/" + p.getId(), "PATCH", body);
                }
            }
        }
    }

    @Override
    public Pictograma criarPictograma(String rotulo, String imagemUrl, String textoDescritivo, String categoria, String prancha, boolean ativa) throws Exception {
        String imgProp = "";
        if (imagemUrl != null && !imagemUrl.isBlank()) {
            imgProp = String.format(
                "\"Imagem\":{\"files\":[{\"name\":\"%s\",\"type\":\"external\",\"external\":{\"url\":\"%s\"}}]},",
                escapeJson(rotulo), escapeJson(imagemUrl)
            );
        }
        String desc = (textoDescritivo != null && !textoDescritivo.isBlank()) ? textoDescritivo : rotulo;
        String pranchaProp = "";
        if (prancha != null && !prancha.isBlank()) {
            pranchaProp = String.format(
                "\"Prancha\":{\"select\":{\"name\":\"%s\"}},\"Pranchas\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]},",
                escapeJson(prancha), escapeJson(prancha)
            );
        }
        String body = String.format(
            "{\"parent\":{\"database_id\":\"%s\"},\"properties\":{" +
            "\"Rótulo\":{\"title\":[{\"text\":{\"content\":\"%s\"}}]}," +
            imgProp +
            pranchaProp +
            "\"Texto Descritivo\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Texto do Áudio\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Personalizado\":{\"checkbox\":%s}," +
            "\"Categoria\":{\"select\":{\"name\":\"%s\"}}," +
            "\"Ativa\":{\"checkbox\":%s}," +
            "\"Ordem na Grade\":{\"number\":%d}," +
            "\"Usos\":{\"number\":0}" +
            "}}",
            DB_PICTOGRAMAS, escapeJson(rotulo), escapeJson(desc), escapeJson(rotulo),
            (imagemUrl != null && !imagemUrl.isBlank()) ? "true" : "false",
            escapeJson(categoria), ativa ? "true" : "false",
            cachePictogramas.size() + 1
        );
        String res = requestApi("/pages", "POST", body);
        String id = extractPageId(res);
        Pictograma novo = new Pictograma(id, rotulo, imagemUrl, desc, imagemUrl != null && !imagemUrl.isBlank(), categoria, "", rotulo, prancha, prancha, "", ativa, cachePictogramas.size() + 1, 0, "");
        cachePictogramas.add(novo);
        return novo;
    }

    @Override
    public Aluno criarOuAtualizarAluno(String id, String nome, String email, String senha, String turma, String status, String perfil, boolean lgpd, String prancha, String tamanhoCartao, boolean modoVoz) throws Exception {
        String tam = (tamanhoCartao == null || tamanhoCartao.isBlank()) ? "Médio" : tamanhoCartao;
        String pranchaInicial = (prancha == null || prancha.isBlank()) ? "Nenhuma" : prancha;
        String props = String.format(
            "\"Nome\":{\"title\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Email\":{\"email\":\"%s\"}," +
            "\"Senha\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Turma\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Status\":{\"select\":{\"name\":\"%s\"}}," +
            "\"Perfil\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Termo LGPD\":{\"checkbox\":%s}," +
            "\"Prancha Ativa\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
            "\"Tamanho Cartao\":{\"select\":{\"name\":\"%s\"}}," +
            "\"Modo Voz\":{\"checkbox\":%s}",
            escapeJson(nome), escapeJson(email), escapeJson(senha), escapeJson(turma),
            escapeJson(status), escapeJson(perfil), lgpd ? "true" : "false", escapeJson(pranchaInicial),
            escapeJson(tam), modoVoz ? "true" : "false"
        );

        if (id != null && !id.isBlank()) {
            requestApi("/pages/" + id, "PATCH", "{\"properties\":{" + props + "}}");
            return new Aluno(id, nome, email, senha, turma, status, perfil, lgpd, pranchaInicial, tam, modoVoz, 0, "");
        } else {
            String body = "{\"parent\":{\"database_id\":\"" + DB_ALUNOS + "\"},\"properties\":{" + props + ",\"Interacoes Hoje\":{\"number\":0}}}";
            String res = requestApi("/pages", "POST", body);
            String newId = extractPageId(res);

            // Registra também nas novas tabelas Usuarios - CSA e TermosDeUso - CSA
            String hoje = LocalDate.now().toString();
            String userBody = String.format(
                "{\"parent\":{\"database_id\":\"%s\"},\"properties\":{" +
                "\"Nome\":{\"title\":[{\"text\":{\"content\":\"%s\"}}]}," +
                "\"Email\":{\"email\":\"%s\"}," +
                "\"Senha Hash\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                "\"Data Cadastro\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                "\"Status\":{\"select\":{\"name\":\"%s\"}}," +
                "\"Tipo Usuario\":{\"select\":{\"name\":\"ALUNO\"}}" +
                "}}",
                DB_USUARIOS, escapeJson(nome), escapeJson(email), escapeJson(senha), escapeJson(hoje),
                "Pendente".equalsIgnoreCase(status) ? "INATIVO" : "ATIVO"
            );
            requestApi("/pages", "POST", userBody);

            String termoBody = String.format(
                "{\"parent\":{\"database_id\":\"%s\"},\"properties\":{" +
                "\"Versao\":{\"title\":[{\"text\":{\"content\":\"1.0 - LGPD\"}}]}," +
                "\"Data Aceite\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}," +
                "\"Aceito\":{\"checkbox\":%s}," +
                "\"Responsavel Nome\":{\"rich_text\":[{\"text\":{\"content\":\"Responsavel de %s\"}}]}," +
                "\"Aluno Nome\":{\"rich_text\":[{\"text\":{\"content\":\"%s\"}}]}" +
                "}}",
                DB_TERMOS, escapeJson(hoje), lgpd ? "true" : "false", escapeJson(nome), escapeJson(nome)
            );
            requestApi("/pages", "POST", termoBody);

            return new Aluno(newId, nome, email, senha, turma, status, perfil, lgpd, pranchaInicial, tam, modoVoz, 0, "");
        }
    }

    private static List<String> extractAllJsonStringsForKey(String jsonBlock, String keyName) {
        List<String> values = new ArrayList<>();
        if (jsonBlock == null || jsonBlock.isEmpty()) return values;
        String needle = "\"" + keyName + "\"";
        int searchFrom = 0;
        while (true) {
            int kIdx = jsonBlock.indexOf(needle, searchFrom);
            if (kIdx < 0) break;
            int colonIdx = jsonBlock.indexOf(':', kIdx + needle.length());
            if (colonIdx < 0) break;
            int i = colonIdx + 1;
            while (i < jsonBlock.length() && Character.isWhitespace(jsonBlock.charAt(i))) i++;
            if (i >= jsonBlock.length() || jsonBlock.charAt(i) != '"') {
                searchFrom = colonIdx + 1;
                continue;
            }
            int startQuote = i + 1;
            StringBuilder raw = new StringBuilder();
            int cur = startQuote;
            boolean esc = false;
            while (cur < jsonBlock.length()) {
                char c = jsonBlock.charAt(cur);
                if (esc) {
                    raw.append('\\').append(c);
                    esc = false;
                } else if (c == '\\') {
                    esc = true;
                } else if (c == '"') {
                    break;
                } else {
                    raw.append(c);
                }
                cur++;
            }
            values.add(unescapeJson(raw.toString()));
            searchFrom = cur + 1;
        }
        return values;
    }

    private static String extractFirstJsonStringForKey(String jsonBlock, String keyName) {
        List<String> list = extractAllJsonStringsForKey(jsonBlock, keyName);
        return list.isEmpty() ? "" : list.get(0).trim();
    }

    private static String extractFileUrl(String pageJson, String propName) {
        String block = extractBlock(pageJson, propName);
        if (block.isEmpty()) return "";
        return extractFirstJsonStringForKey(block, "url");
    }

    private static List<String> splitResultsPages(String json) {
        List<String> pages = new ArrayList<>();
        int resultsIdx = json.indexOf("\"results\"");
        if (resultsIdx < 0) return pages;
        int arrStart = json.indexOf('[', resultsIdx);
        if (arrStart < 0) return pages;

        int depth = 0;
        int objStart = -1;
        boolean inString = false;
        boolean escaped = false;

        for (int i = arrStart + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) { escaped = false; continue; }
            if (c == '\\') { escaped = true; continue; }
            if (c == '"') { inString = !inString; continue; }
            if (inString) continue;

            if (c == '{') {
                if (depth == 0) objStart = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && objStart >= 0) {
                    pages.add(json.substring(objStart, i + 1));
                    objStart = -1;
                }
            } else if (c == ']' && depth == 0) {
                break;
            }
        }
        return pages;
    }

    private static String extractBlock(String json, String propName) {
        String key = "\"" + propName + "\":";
        int idx = json.indexOf(key);
        if (idx < 0) return "";
        int braceStart = json.indexOf('{', idx + key.length());
        if (braceStart < 0) return "";
        int depth = 0;
        boolean inStr = false;
        boolean esc = false;
        for (int i = braceStart; i < json.length(); i++) {
            char c = json.charAt(i);
            if (esc) { esc = false; continue; }
            if (c == '\\') { esc = true; continue; }
            if (c == '"') { inStr = !inStr; continue; }
            if (inStr) continue;
            if (c == '{') depth++;
            else if (c == '}') {
                depth--;
                if (depth == 0) return json.substring(braceStart, i + 1);
            }
        }
        return "";
    }

    private static String extractPageId(String pageJson) {
        Matcher m = Pattern.compile("\"object\"\\s*:\\s*\"page\"\\s*,\\s*\"id\"\\s*:\\s*\"([^\"]+)\"").matcher(pageJson);
        if (m.find()) return m.group(1);
        Matcher m2 = Pattern.compile("\"id\"\\s*:\\s*\"([0-9a-fA-F\\-]{36})\"").matcher(pageJson);
        return m2.find() ? m2.group(1) : "";
    }

    private static String extractPropPlainText(String pageJson, String propName) {
        String block = extractBlock(pageJson, propName);
        if (block.isEmpty()) return "";
        List<String> parts = extractAllJsonStringsForKey(block, "plain_text");
        return String.join("", parts).trim();
    }

    private static String extractEmailProp(String pageJson, String propName) {
        String block = extractBlock(pageJson, propName);
        if (block.isEmpty()) return "";
        return extractFirstJsonStringForKey(block, "email");
    }

    private static String extractSelectName(String pageJson, String propName) {
        String block = extractBlock(pageJson, propName);
        if (block.isEmpty()) return "";
        return extractFirstJsonStringForKey(block, "name");
    }

    private static boolean extractCheckbox(String pageJson, String propName, boolean defaultVal) {
        String block = extractBlock(pageJson, propName);
        if (block.isEmpty()) return defaultVal;
        Matcher m = Pattern.compile("\"checkbox\"\\s*:\\s*(true|false)").matcher(block);
        return m.find() ? Boolean.parseBoolean(m.group(1)) : defaultVal;
    }

    private static int extractNumber(String pageJson, String propName, int defaultVal) {
        String block = extractBlock(pageJson, propName);
        if (block.isEmpty()) return defaultVal;
        Matcher m = Pattern.compile("\"number\"\\s*:\\s*([0-9]+)").matcher(block);
        return m.find() ? Integer.parseInt(m.group(1)) : defaultVal;
    }

    public static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    private static String unescapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (i + 4 < s.length()) {
                            String hex = s.substring(i + 1, i + 5);
                            sb.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                        break;
                    default: sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
