# Projeto CSA — Sistema de Comunicação Suplementar e Alternativa

Sistema desenvolvido para o apoio pedagógico de estudantes não verbais na educação inclusiva (como alunos com Transtorno do Espectro Autista, paralisia cerebral ou deficiências neuromotoras), substituindo cartões físicos por pranchas digitais interativas com pictogramas do acervo público **ARASAAC** e síntese de voz (*Text-to-Speech* — TTS).

Projeto interdisciplinar desenvolvido no curso de **Ciência da Computação** da **Universidade do Estado do Rio Grande do Norte (UERN)** — Campus Avançado de Natal (2026), integrando as disciplinas de **Programação Orientada a Objetos (POO)**, **Banco de Dados (BD)** e **Análise e desenvolvimento de sistemas**.

**Autores:** Geovane Guilherme e Sayan Bruno.

---

## 1. Resumo do que foi implementado

### 1.1 Arquitetura Orientada a Objetos (Java / POO)
O sistema foi estruturado em camadas e pacotes sob `src/br/edu/csa/`, aplicando os principais pilares da Programação Orientada a Objetos:

- **Abstração, Encapsulamento, Herança e Polimorfismo (`br.edu.csa.model`):**
  - Hierarquia de usuários baseada na classe abstrata `Usuario`, especializada em `Aluno` e `Professor`, com `Administrador` herdando de `Professor`. Cada subclasse sobrescreve comportamentos polimórficos como `getRole()`, `getHomeScreen()` e regras de validação (`validarAutenticacao`).
  - Entidades de domínio encapsuladas com validação nos *setters*: `Instituicao`, `ResponsavelLegal`, `TermosDeUso`, `Prancha`, `ItemPrancha`, `Categoria`, `Pictograma`, `Interacao`, `Arquivo`, `Audio` e enumeração `StatusUsuario`.
  - Conformidade com a **LGPD (Lei nº 13.709/2018)**: validação formal do aceite dos termos de uso pelo responsável legal (`validarAcessoLgpd()` e `validarAutorizacaoCriacaoPerfil()`) sem armazenamento de diagnósticos clínicos.
- **Tratamento de Exceções Personalizadas (`br.edu.csa.exception`):**
  - Hierarquia própria com a exceção verificada base `CsaException` e exceções específicas de negócio e infraestrutura: `AutenticacaoException`, `AutorizacaoLgpdException`, `DadosInvalidosException`, `EntidadeNaoEncontradaException` e `PersistenciaException`.
- **Padrão Repository / DAO com JDBC Puro (`br.edu.csa.repository`):**
  - Interface `CsaRepository` desacoplando a camada de persistência, com implementação principal em `MySqlCsaRepository` (além da implementação alternativa `NotionCsaRepository`).
  - Classe `JdbcCrudDashboardDao` para operações CRUD completas e consultas analíticas do Dashboard usando exclusivamente **JDBC** (`mysql-connector-j.jar`) e `PreparedStatement` para prevenção contra *SQL Injection*, além de *fallback* transparente em memória caso o servidor MySQL ainda não esteja iniciado.

### 1.2 Banco de Dados Relacional (MySQL 8.0)
- Esquema relacional normalizado até a **Terceira Forma Normal (3FN)** em `database/schema_mysql.sql`, com codificação `utf8mb4` e motor `InnoDB`.
- **12 tabelas** com integridade referencial (`ON DELETE CASCADE` e `ON DELETE SET NULL`): `Instituicao`, `Professor`, `Turma`, `Aluno`, `Responsavel`, `Termos`, `Pranchas`, `CATEGORIA`, `Pictograma`, `Sessao_Uso_Prancha`, `Historico_Interacao_Cartao` e `Interacao`.
- **20 consultas SQL** analíticas e operacionais sincronizadas entre `schema_mysql.sql` e `MySqlCsaRepository.java`, utilizando junções (`INNER JOIN`, `LEFT JOIN`), agregações (`COUNT`, `SUM`, `AVG`, `MAX`), funções temporais e cláusulas avançadas (`IN`, `NOT IN`, `SOME`, `ANY`, `HAVING` e `ALL`).

### 1.3 Interfaces do Sistema
- **Aplicação Web (`MainServer.java` + `Aplicacao_CSA_Wireframe (1).html`):**
  - Servidor HTTP nativo em Java (`com.sun.net.httpserver.HttpServer`) na porta `8090`, servindo a interface *web* e os endpoints JSON (`/api/state`, `/api/interacao`, `/api/prancha/ativar`, execução das 20 consultas SQL).
  - Perfis separados para **Aluno** (prancha de comunicação com filtros de categoria, pictogramas ARASAAC e voz TTS) e **Professor** (painel da turma, gestão de pranchas, histórico de interações e painel ao vivo das 20 consultas SQL).
- **Aplicação Desktop (`CsaDesktopApp.java` — Java Swing):**
  - Interface gráfica para CRUD completo integrado ao MySQL (**Instituições**, **Professores**, **Alunos** e **Pictogramas** com pré-visualização de imagem) e **Dashboard** com indicadores (KPIs), filtros e gráfico de barras.

---

## 2. Estrutura do Projeto

```text
Projeto CSA/
├── src/br/edu/csa/
│   ├── MainServer.java                  # Servidor HTTP Java e API REST (porta 8090)
│   ├── exception/                       # Hierarquia de exceções personalizadas (POO)
│   ├── model/                           # Classes de domínio (herança, polimorfismo, LGPD)
│   ├── repository/                      # Interface CsaRepository, MySQL JDBC e DAO CRUD
│   └── ui/
│       └── CsaDesktopApp.java           # Aplicação Desktop Swing (CRUD + Dashboard)
├── database/
│   └── schema_mysql.sql                 # Script DDL/DML completo (3FN + dados + 20 consultas)
├── lib/
│   └── mysql-connector-j.jar            # Driver JDBC oficial do MySQL
├── Aplicacao_CSA_Wireframe (1).html     # Front-end Web servido pelo MainServer
├── iniciar_csa.bat                      # Script Windows: compila e abre Web + Desktop Swing
├── iniciar_aplicacao_web_csa.bat        # Script Windows: compila e abre a Aplicação Web
├── .env.example                         # Modelo de variáveis de ambiente
└── README.md                            # Documentação do projeto
```

---

## 3. Pré-requisitos

- **Java Development Kit (JDK) 17 ou superior** (`javac` e `java` disponíveis no `PATH`).
- **MySQL Server 8.0 ou superior** em execução na porta padrão `3306` *(opcional para visualização inicial, pois o sistema possui fallback em memória, mas necessário para persistência real e execução das consultas SQL no banco)*.
- **Navegador Web** atualizado (Chrome, Edge ou Firefox) para acessar a interface *web* e o recurso de síntese de voz (TTS).

---

## 4. Instalação e Configuração

### Passo 1 — Clonar o repositório
```bash
git clone <https://github.com/geovane2606/Projeto-CSA/settings>
cd "Projeto CSA"
```

### Passo 2 — Configurar as variáveis de ambiente (`.env`)
Crie um arquivo `.env` na raiz do projeto a partir do arquivo `.env.example`:

- **Windows (PowerShell):**
  ```powershell
  Copy-Item .env.example .env
  ```
- **Linux / macOS:**
  ```bash
  cp .env.example .env
  ```

Abra o arquivo `.env` e informe o usuário e a senha da sua instância local do MySQL:

```env
DB_PROVIDER=MYSQL
MYSQL_URL=jdbc:mysql://localhost:3306/csa_db?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Recife&allowMultiQueries=true&allowPublicKeyRetrieval=true&useSSL=false
MYSQL_USER=root
MYSQL_PASSWORD=sua_senha_do_mysql
```

### Passo 3 — Criar e povoar o banco de dados MySQL
O sistema tenta inicializar o esquema automaticamente ao conectar no MySQL, mas recomenda-se executar o script SQL previamente no **MySQL Workbench** ou via linha de comando:

```bash
mysql -u root -p < database/schema_mysql.sql
```

Esse comando cria o banco `csa_db`, as 12 tabelas normalizadas e insere os registros iniciais (instituições, professores, turmas, alunos, responsáveis, termos LGPD, pranchas, categorias, 105 pictogramas ARASAAC, sessões e interações).

---

## 5. Como Executar o Sistema

### Opção A — Execução rápida no Windows (recomendado)

1. **Iniciar o sistema completo (Servidor Web + Interface Desktop CRUD/Dashboard):**
   Dê duplo clique ou execute no terminal:
   ```cmd
   iniciar_csa.bat
   ```
   - Compila todas as classes Java em `bin/`.
   - Inicia o servidor *web* em segundo plano na porta `8090` (`http://localhost:8090`).
   - Abre a janela desktop **Sistema de CRUD (CSA)** em Java Swing.

2. **Iniciar apenas a Aplicação Web:**
   ```cmd
   iniciar_aplicacao_web_csa.bat
   ```
   - Compila o projeto, inicia o `MainServer` e abre automaticamente `http://localhost:8090` no navegador.

---

### Opção B — Compilação e execução manual via terminal

#### Windows (CMD / PowerShell)
```powershell
mkdir bin -Force
javac -encoding UTF-8 -cp "lib/*" -d bin src\br\edu\csa\exception\*.java src\br\edu\csa\model\*.java src\br\edu\csa\repository\*.java src\br\edu\csa\ui\*.java src\br\edu\csa\MainServer.java
```

- Para iniciar o **Servidor Web** (`http://localhost:8090`):
  ```powershell
  java -Dfile.encoding=UTF-8 -cp "bin;lib/*" br.edu.csa.MainServer
  ```
- Em outro terminal, para iniciar a **Aplicação Desktop (Java Swing)**:
  ```powershell
  java -Dfile.encoding=UTF-8 -cp "bin;lib/*" br.edu.csa.ui.CsaDesktopApp
  ```

#### Linux / macOS
```bash
mkdir -p bin
javac -encoding UTF-8 -cp "lib/*" -d bin src/br/edu/csa/exception/*.java src/br/edu/csa/model/*.java src/br/edu/csa/repository/*.java src/br/edu/csa/ui/*.java src/br/edu/csa/MainServer.java
```

- Para iniciar o **Servidor Web** (`http://localhost:8090`):
  ```bash
  java -Dfile.encoding=UTF-8 -cp "bin:lib/*" br.edu.csa.MainServer
  ```
- Em outro terminal, para iniciar a **Aplicação Desktop (Java Swing)**:
  ```bash
  java -Dfile.encoding=UTF-8 -cp "bin:lib/*" br.edu.csa.ui.CsaDesktopApp
  ```

---

## 6. Acesso à Aplicação Web

Com o `MainServer` em execução, acesse no navegador:

```text
http://localhost:8090
```

Na tela de autenticação, o sistema lista automaticamente as contas sincronizadas com o banco `csa_db` (perfis **Professor** e **Aluno**) e disponibiliza acesso direto ao **Painel das 20 Consultas SQL (MySQL)** para inspeção e execução ao vivo. Caso utilize o aplicativo Desktop (`CsaDesktopApp`), também é possível ajustar o usuário e a senha do MySQL diretamente pelo botão de configuração do banco na barra superior.
