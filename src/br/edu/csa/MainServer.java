package br.edu.csa;

import br.edu.csa.exception.AutenticacaoException;
import br.edu.csa.exception.AutorizacaoLgpdException;
import br.edu.csa.exception.CsaException;
import br.edu.csa.exception.DadosInvalidosException;
import br.edu.csa.exception.EntidadeNaoEncontradaException;
import br.edu.csa.exception.PersistenciaException;
import br.edu.csa.model.Aluno;
import br.edu.csa.model.Pictograma;
import br.edu.csa.model.Prancha;
import br.edu.csa.model.Professor;
import br.edu.csa.repository.CsaRepository;
import br.edu.csa.repository.MySqlCsaRepository;
import br.edu.csa.repository.NotionCsaRepository;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servidor Principal Java (POO) da Aplicação CSA.
 */
public class MainServer {

    private static CsaRepository repository;

    public static void main(String[] args) throws Exception {
        String provider = carregarEnv("DB_PROVIDER", "MYSQL");
        if ("NOTION".equalsIgnoreCase(provider)) {
            String apiKey = carregarApiKey();
            repository = new NotionCsaRepository(apiKey);
        } else {
            String jdbcUrl = carregarEnv("MYSQL_URL", "jdbc:mysql://localhost:3306/csa_db?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Recife&allowMultiQueries=true");
            String dbUser = carregarEnv("MYSQL_USER", "root");
            String dbPass = carregarEnv("MYSQL_PASSWORD", "");
            repository = new MySqlCsaRepository(jdbcUrl, dbUser, dbPass);
        }

        int port = 8090;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", exchange -> {
            addCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            File htmlFile = new File("Aplicacao_CSA_Wireframe (1).html");
            if (!htmlFile.exists()) {
                sendJson(exchange, 404, "{\"error\":\"Arquivo HTML nao encontrado\"}");
                return;
            }
            byte[] bytes = Files.readAllBytes(htmlFile.toPath());
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.createContext("/api/state", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                List<Aluno> alunos = repository.listarAlunos();
                List<Professor> profs = repository.listarProfessores();
                List<Pictograma> pictogramas = repository.listarPictogramas();
                List<Prancha> pranchas = repository.listarPranchas();
                String json = montarStateJson(alunos, profs, pictogramas, pranchas);
                sendJson(exchange, 200, json);
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        server.createContext("/api/interacao", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String alunoId = extrairCampo(body, "alunoId");
                String nomeAluno = extrairCampo(body, "nomeAluno");
                String prancha = extrairCampo(body, "prancha");
                List<String> pictogramas = extrairLista(body, "pictogramas");

                repository.registrarInteracao(alunoId, nomeAluno, pictogramas, prancha);
                sendJson(exchange, 200, "{\"ok\":true}");
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        server.createContext("/api/prancha/ativar", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String turma = extrairCampo(body, "turma");
                String prancha = extrairCampo(body, "prancha");
                String professorEmail = extrairCampo(body, "professorEmail");
                boolean ativa = !"false".equalsIgnoreCase(extrairCampo(body, "ativa"));

                repository.definirPranchaAtiva(turma, prancha, professorEmail, ativa);
                sendJson(exchange, 200, "{\"ok\":true}");
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        // POST /api/prancha/criar -> Cria/Edita prancha com suporte a múltiplos alunos e isolamento por professor
        server.createContext("/api/prancha/criar", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String nomeAnterior = extrairCampo(body, "nomeAnterior");
                String nomePrancha = extrairCampo(body, "nomePrancha");
                String professorEmail = extrairCampo(body, "professorEmail");
                String professorNome = extrairCampo(body, "professorNome");
                String turma = extrairCampo(body, "turma");
                boolean ativar = !"false".equalsIgnoreCase(extrairCampo(body, "ativar"));
                List<String> pictogramaIds = extrairLista(body, "pictogramaIds");
                List<String> alunosVinculados = extrairLista(body, "alunosVinculados");
                if (alunosVinculados.isEmpty()) {
                    String single = extrairCampo(body, "alunoVinculado");
                    if (!single.isBlank() && !"Nenhum".equalsIgnoreCase(single)) {
                        alunosVinculados = Prancha.parseDelimitedList(single);
                    }
                }

                repository.criarPranchaComPictogramas(nomeAnterior, nomePrancha, pictogramaIds, alunosVinculados, professorEmail, professorNome, turma, ativar);
                sendJson(exchange, 200, "{\"ok\":true}");
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        // POST /api/aluno/configurar -> Define Prancha do Dia, Tamanho dos Cartões (Médio, Grande, Extra) e Modo Voz
        server.createContext("/api/aluno/configurar", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String alunoId = extrairCampo(body, "alunoId");
                String pranchaDoDia = extrairCampo(body, "pranchaDoDia");
                String tamanhoCartao = extrairCampo(body, "tamanhoCartao");
                boolean modoVoz = !"false".equalsIgnoreCase(extrairCampo(body, "modoVoz"));

                repository.configurarAlunoPrancha(alunoId, pranchaDoDia, tamanhoCartao, modoVoz);
                sendJson(exchange, 200, "{\"ok\":true}");
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        server.createContext("/api/pictograma", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String rotulo = extrairCampo(body, "rotulo");
                String imagemUrl = extrairCampo(body, "imagemUrl");
                String textoDescritivo = extrairCampo(body, "textoDescritivo");
                String categoria = extrairCampo(body, "categoria");
                String prancha = extrairCampo(body, "prancha");
                boolean ativa = "true".equalsIgnoreCase(extrairCampo(body, "ativa"));

                Pictograma criado = repository.criarPictograma(rotulo, imagemUrl, textoDescritivo, categoria, prancha, ativa);
                sendJson(exchange, 200, "{\"ok\":true,\"id\":\"" + NotionCsaRepository.escapeJson(criado.getId()) + "\"}");
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        server.createContext("/api/aluno", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String id = extrairCampo(body, "id");
                String nome = extrairCampo(body, "nome");
                String email = extrairCampo(body, "email");
                String senha = extrairCampo(body, "senha");
                String turma = extrairCampo(body, "turma");
                String status = extrairCampo(body, "status");
                String perfil = extrairCampo(body, "perfil");
                boolean lgpd = "true".equalsIgnoreCase(extrairCampo(body, "lgpd"));
                String prancha = extrairCampo(body, "prancha");
                String tamanhoCartao = extrairCampo(body, "tamanhoCartao");
                if (tamanhoCartao.isEmpty()) tamanhoCartao = "Médio";
                String modoVozStr = extrairCampo(body, "modoVoz");
                boolean modoVoz = modoVozStr.isEmpty() || "true".equalsIgnoreCase(modoVozStr);

                Aluno salvo = repository.criarOuAtualizarAluno(id, nome, email, senha, turma, status, perfil, lgpd, prancha, tamanhoCartao, modoVoz);
                sendJson(exchange, 200, "{\"ok\":true,\"id\":\"" + NotionCsaRepository.escapeJson(salvo.getId()) + "\"}");
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        // GET /api/mysql/queries -> Retorna todas as 20 consultas SQL foco com seus resultados
        server.createContext("/api/mysql/queries", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String json = repository.listarConsultasSqlJson();
                sendJson(exchange, 200, json);
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        // GET /api/mysql/query?id=1..20 -> Executa uma consulta específica das 20
        server.createContext("/api/mysql/query", exchange -> {
            try {
                addCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
                String query = exchange.getRequestURI().getQuery();
                int idConsulta = 1;
                if (query != null && query.contains("id=")) {
                    String val = query.substring(query.indexOf("id=") + 3).split("&")[0];
                    try {
                        idConsulta = Integer.parseInt(val.trim());
                    } catch (NumberFormatException nfe) {
                        throw new DadosInvalidosException("id", "O parâmetro 'id' da consulta deve ser numérico.", nfe);
                    }
                }
                String json = repository.executarConsultaSqlJson(idConsulta);
                sendJson(exchange, 200, json);
            } catch (Exception e) {
                tratarErroHttp(exchange, e);
            } finally {
                exchange.close();
            }
        });

        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("==========================================================");
        System.out.println(" Servidor Java (POO + MySQL) CSA iniciado em: http://localhost:" + port);
        System.out.println("==========================================================");
    }

    private static String carregarEnv(String chave, String valorPadrao) {
        try {
            File env = new File(".env");
            if (env.exists()) {
                for (String line : Files.readAllLines(env.toPath(), StandardCharsets.UTF_8)) {
                    String t = line.trim();
                    if (t.isEmpty() || t.startsWith("#")) continue;
                    if (t.startsWith(chave + "=")) {
                        return t.substring((chave + "=").length()).trim();
                    }
                }
            }
        } catch (Exception ignored) {}
        String sys = System.getenv(chave);
        return (sys != null) ? sys : valorPadrao;
    }

    private static String carregarApiKey() {
        try {
            File env = new File(".env");
            if (env.exists()) {
                for (String line : Files.readAllLines(env.toPath(), StandardCharsets.UTF_8)) {
                    if (line.trim().startsWith("NOTION_API_KEY=")) {
                        return line.trim().substring("NOTION_API_KEY=".length()).trim();
                    }
                }
            }
        } catch (Exception ignored) {}
        String sys = System.getenv("NOTION_API_KEY");
        return (sys != null && !sys.isBlank()) ? sys : "";
    }

    private static String montarStateJson(List<Aluno> alunos, List<Professor> profs, List<Pictograma> pictogramas, List<Prancha> pranchas) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"ok\":true,\"alunos\":[");
        for (int i = 0; i < alunos.size(); i++) {
            Aluno a = alunos.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(
                "{\"id\":\"%s\",\"nome\":\"%s\",\"iniciais\":\"%s\",\"email\":\"%s\",\"senha\":\"%s\",\"turma\":\"%s\",\"status\":\"%s\",\"perfil\":\"%s\",\"lgpd\":%s,\"prancha\":\"%s\",\"tamanhoCartao\":\"%s\",\"modoVoz\":%s,\"interacoes\":%d,\"historico\":\"%s\"}",
                NotionCsaRepository.escapeJson(a.getId()),
                NotionCsaRepository.escapeJson(a.getNome()),
                NotionCsaRepository.escapeJson(a.getIniciais()),
                NotionCsaRepository.escapeJson(a.getEmail()),
                NotionCsaRepository.escapeJson(a.getSenha()),
                NotionCsaRepository.escapeJson(a.getTurma()),
                NotionCsaRepository.escapeJson(a.getStatus()),
                NotionCsaRepository.escapeJson(a.getPerfil()),
                a.isTermoLgpd() ? "true" : "false",
                NotionCsaRepository.escapeJson(a.getPranchaAtiva()),
                NotionCsaRepository.escapeJson(a.getTamanhoCartao()),
                a.isModoVoz() ? "true" : "false",
                a.getInteracoesHoje(),
                NotionCsaRepository.escapeJson(a.getHistorico())
            ));
        }
        sb.append("],\"professores\":[");
        for (int i = 0; i < profs.size(); i++) {
            Professor p = profs.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(
                "{\"id\":\"%s\",\"nome\":\"%s\",\"iniciais\":\"%s\",\"email\":\"%s\",\"senha\":\"%s\",\"turma\":\"%s\",\"prancha\":\"%s\",\"cargo\":\"%s\"}",
                NotionCsaRepository.escapeJson(p.getId()),
                NotionCsaRepository.escapeJson(p.getNome()),
                NotionCsaRepository.escapeJson(p.getIniciais()),
                NotionCsaRepository.escapeJson(p.getEmail()),
                NotionCsaRepository.escapeJson(p.getSenha()),
                NotionCsaRepository.escapeJson(p.getTurma()),
                NotionCsaRepository.escapeJson(p.getPranchaAtiva()),
                NotionCsaRepository.escapeJson(p.getCargo())
            ));
        }
        sb.append("],\"pictogramas\":[");
        for (int i = 0; i < pictogramas.size(); i++) {
            Pictograma pic = pictogramas.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(
                "{\"id\":\"%s\",\"rotulo\":\"%s\",\"imagemUrl\":\"%s\",\"textoDescritivo\":\"%s\",\"personalizado\":%s,\"categoria\":\"%s\",\"audioUrl\":\"%s\",\"textoAudio\":\"%s\",\"prancha\":\"%s\",\"pranchas\":\"%s\",\"alunosVinculados\":\"%s\",\"ativa\":%s,\"ordem\":%d,\"usos\":%d,\"ultimoUso\":\"%s\"}",
                NotionCsaRepository.escapeJson(pic.getId()),
                NotionCsaRepository.escapeJson(pic.getRotulo()),
                NotionCsaRepository.escapeJson(pic.getImagemUrl()),
                NotionCsaRepository.escapeJson(pic.getTextoDescritivo()),
                pic.isPersonalizado() ? "true" : "false",
                NotionCsaRepository.escapeJson(pic.getCategoria()),
                NotionCsaRepository.escapeJson(pic.getAudioUrl()),
                NotionCsaRepository.escapeJson(pic.getTextoAudio()),
                NotionCsaRepository.escapeJson(pic.getPrancha()),
                NotionCsaRepository.escapeJson(pic.getPranchas()),
                NotionCsaRepository.escapeJson(pic.getAlunosVinculados()),
                pic.isAtiva() ? "true" : "false",
                pic.getOrdem(),
                pic.getUsos(),
                NotionCsaRepository.escapeJson(pic.getUltimoUso())
            ));
        }
        sb.append("],\"pranchas\":[");
        for (int i = 0; i < pranchas.size(); i++) {
            Prancha pr = pranchas.get(i);
            if (i > 0) sb.append(",");
            String alunosJson = pr.getAlunosVinculados().stream()
                    .map(a -> "\"" + NotionCsaRepository.escapeJson(a) + "\"")
                    .collect(Collectors.joining(","));
            String picsJson = pr.getPictogramaIds().stream()
                    .map(pid -> "\"" + NotionCsaRepository.escapeJson(pid) + "\"")
                    .collect(Collectors.joining(","));
            sb.append(String.format(
                "{\"id\":\"%s\",\"nome\":\"%s\",\"professorEmail\":\"%s\",\"professorNome\":\"%s\",\"turma\":\"%s\",\"alunosVinculados\":[%s],\"pictogramaIds\":[%s],\"layout\":\"%s\",\"ativa\":%s,\"dataCriacao\":\"%s\"}",
                NotionCsaRepository.escapeJson(pr.getId()),
                NotionCsaRepository.escapeJson(pr.getNome()),
                NotionCsaRepository.escapeJson(pr.getProfessorEmail()),
                NotionCsaRepository.escapeJson(pr.getProfessorNome()),
                NotionCsaRepository.escapeJson(pr.getTurma()),
                alunosJson,
                picsJson,
                NotionCsaRepository.escapeJson(pr.getLayout()),
                pr.isAtiva() ? "true" : "false",
                NotionCsaRepository.escapeJson(pr.getDataCriacao())
            ));
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String extrairCampo(String json, String campo) {
        if (json == null) return "";
        String needle = "\"" + campo + "\"";
        int kIdx = json.indexOf(needle);
        if (kIdx < 0) return "";
        int colonIdx = json.indexOf(':', kIdx + needle.length());
        if (colonIdx < 0) return "";
        int i = colonIdx + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i >= json.length()) return "";
        if (json.charAt(i) == '"') {
            StringBuilder sb = new StringBuilder();
            int cur = i + 1;
            boolean esc = false;
            while (cur < json.length()) {
                char c = json.charAt(cur);
                if (esc) {
                    sb.append(c);
                    esc = false;
                } else if (c == '\\') {
                    esc = true;
                } else if (c == '"') {
                    break;
                } else {
                    sb.append(c);
                }
                cur++;
            }
            return sb.toString();
        } else {
            int start = i;
            while (i < json.length() && ",}\n\r\t ".indexOf(json.charAt(i)) < 0) i++;
            return json.substring(start, i).trim();
        }
    }

    private static List<String> extrairLista(String json, String campo) {
        List<String> res = new ArrayList<>();
        if (json == null) return res;
        String needle = "\"" + campo + "\"";
        int kIdx = json.indexOf(needle);
        if (kIdx < 0) return res;
        int arrStart = json.indexOf('[', kIdx + needle.length());
        if (arrStart < 0) return res;
        int arrEnd = json.indexOf(']', arrStart);
        if (arrEnd < 0) return res;
        String sub = json.substring(arrStart + 1, arrEnd);
        int i = 0;
        while (i < sub.length()) {
            int q1 = sub.indexOf('"', i);
            if (q1 < 0) break;
            StringBuilder sb = new StringBuilder();
            int cur = q1 + 1;
            boolean esc = false;
            while (cur < sub.length()) {
                char c = sub.charAt(cur);
                if (esc) {
                    sb.append(c);
                    esc = false;
                } else if (c == '\\') {
                    esc = true;
                } else if (c == '"') {
                    break;
                } else {
                    sb.append(c);
                }
                cur++;
            }
            res.add(sb.toString());
            i = cur + 1;
        }
        return res;
    }

    private static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PATCH, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void tratarErroHttp(HttpExchange exchange, Exception e) throws IOException {
        int status = 500;
        String codigo = "CSA_ERRO_INTERNO";
        if (e instanceof DadosInvalidosException) {
            status = 400;
            codigo = ((DadosInvalidosException) e).getCodigoErro();
        } else if (e instanceof AutenticacaoException) {
            status = 401;
            codigo = ((AutenticacaoException) e).getCodigoErro();
        } else if (e instanceof AutorizacaoLgpdException) {
            status = 403;
            codigo = ((AutorizacaoLgpdException) e).getCodigoErro();
        } else if (e instanceof EntidadeNaoEncontradaException) {
            status = 404;
            codigo = ((EntidadeNaoEncontradaException) e).getCodigoErro();
        } else if (e instanceof PersistenciaException) {
            status = 500;
            codigo = ((PersistenciaException) e).getCodigoErro();
            e.printStackTrace();
        } else if (e instanceof CsaException) {
            status = 400;
            codigo = ((CsaException) e).getCodigoErro();
        } else {
            e.printStackTrace();
        }
        String msg = e.getMessage() != null ? e.getMessage() : "Erro inesperado no servidor CSA.";
        sendJson(exchange, status,
            "{\"ok\":false,\"code\":\"" + NotionCsaRepository.escapeJson(codigo) +
            "\",\"error\":\"" + NotionCsaRepository.escapeJson(msg) + "\"}");
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
