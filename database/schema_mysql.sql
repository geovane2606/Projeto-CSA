

CREATE DATABASE IF NOT EXISTS csa_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE csa_db;

SET NAMES utf8mb4;

-- ============================================================================
-- 1. TABELA: Instituicao
-- ============================================================================
CREATE TABLE IF NOT EXISTS Instituicao (
    CNPJ BIGINT PRIMARY KEY,
    Nome_instituicao VARCHAR(150) NOT NULL,
    Municipio VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. TABELA: Professor
-- ============================================================================
CREATE TABLE IF NOT EXISTS Professor (
    Id_professor INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL DEFAULT '1234',
    matricula_professor VARCHAR(50) NOT NULL UNIQUE,
    funcao VARCHAR(100) NOT NULL,
    cargo VARCHAR(100) NOT NULL,
    idInstituicao BIGINT NOT NULL,
    turma_codigo VARCHAR(20) DEFAULT '3A',
    prancha_ativa VARCHAR(120) DEFAULT 'Aula de Ciências — Animais',
    CONSTRAINT fk_prof_instituicao FOREIGN KEY (idInstituicao) REFERENCES Instituicao(CNPJ) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. TABELA: Turma
-- ============================================================================
CREATE TABLE IF NOT EXISTS Turma (
    Id_turma INT AUTO_INCREMENT PRIMARY KEY,
    codigo_turma VARCHAR(20) NOT NULL DEFAULT '3A',
    Ano_letivo INT NOT NULL,
    Turno VARCHAR(30) NOT NULL,
    idProfessor INT NOT NULL,
    IdInstituicao BIGINT NOT NULL,
    CONSTRAINT fk_turma_professor FOREIGN KEY (idProfessor) REFERENCES Professor(Id_professor) ON DELETE CASCADE,
    CONSTRAINT fk_turma_instituicao FOREIGN KEY (IdInstituicao) REFERENCES Instituicao(CNPJ) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 4. TABELA: Aluno
-- ============================================================================
CREATE TABLE IF NOT EXISTS Aluno (
    Id_aluno INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    matricula VARCHAR(50) NOT NULL UNIQUE,
    NivelCognitivo VARCHAR(100) NOT NULL,
    idTurma INT NOT NULL,
    email VARCHAR(150),
    senha VARCHAR(100) DEFAULT '1234',
    status_acesso VARCHAR(30) DEFAULT 'Ativo',
    prancha_ativa VARCHAR(120) DEFAULT 'Aula de Ciências — Animais',
    tamanho_cartao VARCHAR(20) DEFAULT 'Médio',
    modo_voz BOOLEAN DEFAULT TRUE,
    interacoes_hoje INT DEFAULT 0,
    historico_recente TEXT,
    CONSTRAINT fk_aluno_turma FOREIGN KEY (idTurma) REFERENCES Turma(Id_turma) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 5. TABELA: Responsavel
-- ============================================================================
CREATE TABLE IF NOT EXISTS Responsavel (
    Id_responsavel INT AUTO_INCREMENT PRIMARY KEY,
    nome_parente VARCHAR(120) NOT NULL,
    Grau_parentesco VARCHAR(50) NOT NULL,
    telefone VARCHAR(30),
    email VARCHAR(150)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 6. TABELA: Termos
-- ============================================================================
CREATE TABLE IF NOT EXISTS Termos (
    Id_termo INT AUTO_INCREMENT PRIMARY KEY,
    idResponsavel INT,
    idAluno INT NOT NULL,
    Aceite BOOLEAN DEFAULT FALSE,
    dataAceite DATETIME,
    VersaoTermos VARCHAR(20) DEFAULT '1.0',
    CONSTRAINT fk_termos_responsavel FOREIGN KEY (idResponsavel) REFERENCES Responsavel(Id_responsavel) ON DELETE SET NULL,
    CONSTRAINT fk_termos_aluno FOREIGN KEY (idAluno) REFERENCES Aluno(Id_aluno) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 7. TABELA: Pranchas
-- ============================================================================
CREATE TABLE IF NOT EXISTS Pranchas (
    Id_prancha INT AUTO_INCREMENT PRIMARY KEY,
    nome_prancha VARCHAR(120) NOT NULL UNIQUE,
    descricao VARCHAR(255),
    StatusPrancha BOOLEAN DEFAULT TRUE,
    professor_email VARCHAR(150) DEFAULT 'ana.costa@escola.edu.br',
    professor_nome VARCHAR(120) DEFAULT 'Ana Costa',
    turma VARCHAR(20) DEFAULT '3A',
    alunos_vinculados TEXT,
    pictograma_ids TEXT,
    layout VARCHAR(20) DEFAULT '4x3',
    data_criacao DATE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 8. TABELA: CATEGORIA
-- ============================================================================
CREATE TABLE IF NOT EXISTS CATEGORIA (
    Id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nome_categoria VARCHAR(80) NOT NULL,
    URL_icone VARCHAR(255),
    idPranchas INT,
    CONSTRAINT fk_categoria_prancha FOREIGN KEY (idPranchas) REFERENCES Pranchas(Id_prancha) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 9. TABELA: Pictograma
-- ============================================================================
CREATE TABLE IF NOT EXISTS Pictograma (
    Id_pictograma INT AUTO_INCREMENT PRIMARY KEY,
    nome_pictograma VARCHAR(100) NOT NULL,
    Descricao_pictograma VARCHAR(255),
    URL_pict VARCHAR(500),
    DataCadastro DATETIME DEFAULT CURRENT_TIMESTAMP,
    idCATEGORIA INT NOT NULL,
    personalizado BOOLEAN DEFAULT FALSE,
    audio_url VARCHAR(500) DEFAULT '',
    texto_audio VARCHAR(255) DEFAULT '',
    prancha_nome VARCHAR(120) DEFAULT 'Aula de Ciências — Animais',
    ativa BOOLEAN DEFAULT TRUE,
    ordem INT DEFAULT 1,
    usos INT DEFAULT 0,
    ultimo_uso VARCHAR(150) DEFAULT '',
    CONSTRAINT fk_pictograma_categoria FOREIGN KEY (idCATEGORIA) REFERENCES CATEGORIA(Id_categoria) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 10. TABELA: Sessao_Uso_Prancha
-- ============================================================================
CREATE TABLE IF NOT EXISTS Sessao_Uso_Prancha (
    Id_sessao INT AUTO_INCREMENT PRIMARY KEY,
    idAluno INT NOT NULL,
    idPrancha INT NOT NULL,
    Data_hora_inicio DATETIME NOT NULL,
    Data_hora_fim DATETIME NOT NULL,
    CONSTRAINT fk_sessao_aluno FOREIGN KEY (idAluno) REFERENCES Aluno(Id_aluno) ON DELETE CASCADE,
    CONSTRAINT fk_sessao_prancha FOREIGN KEY (idPrancha) REFERENCES Pranchas(Id_prancha) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 11. TABELA: Historico_Interacao_Cartao
-- ============================================================================
CREATE TABLE IF NOT EXISTS Historico_Interacao_Cartao (
    id_interacao_aluno INT AUTO_INCREMENT PRIMARY KEY,
    idSessao_Uso_Prancha INT NOT NULL,
    idPictograma INT NOT NULL,
    tipo_toque VARCHAR(40) NOT NULL,
    toque_com_audio BOOLEAN DEFAULT TRUE,
    times_toque DATETIME NOT NULL,
    tempo_resposta DATETIME NOT NULL,
    CONSTRAINT fk_hist_sessao FOREIGN KEY (idSessao_Uso_Prancha) REFERENCES Sessao_Uso_Prancha(Id_sessao) ON DELETE CASCADE,
    CONSTRAINT fk_hist_pictograma FOREIGN KEY (idPictograma) REFERENCES Pictograma(Id_pictograma) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 12. TABELA: Interacao (Auditoria de Dispositivos / Professores nas Pranchas)
-- ============================================================================
CREATE TABLE IF NOT EXISTS Interacao (
    Id_interacao INT AUTO_INCREMENT PRIMARY KEY,
    idProfessor INT NOT NULL,
    idPranchas INT NOT NULL,
    dispositivo VARCHAR(80) NOT NULL,
    dataHora DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interacao_professor FOREIGN KEY (idProfessor) REFERENCES Professor(Id_professor) ON DELETE CASCADE,
    CONSTRAINT fk_interacao_prancha FOREIGN KEY (idPranchas) REFERENCES Pranchas(Id_prancha) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;



-- 1. Instituições
INSERT IGNORE INTO Instituicao (CNPJ, Nome_instituicao, Municipio) VALUES
(1868811000171, 'Escola Estadual Almirante tamandaré', 'Extremoz'),
(29384927458234, 'MIGUELINO', 'Natal'),
(93857493845928, 'CMEI PADRE ROSSEAU', 'Natal'),
(98765432000155, 'Centro Educacional Especial Dom Bosco', 'Olinda');

-- 2. Professores
INSERT IGNORE INTO Professor (Id_professor, nome, email, senha, matricula_professor, funcao, cargo, idInstituicao, turma_codigo, prancha_ativa) VALUES
(5, 'Sayan Bruno', 'sayanbruno@gmail.com', '1234', '528989423498', 'Lecionar', 'Professor', 1868811000171, '3A', 'Aula de Ciências — Animais'),
(6, 'Geovane Guilherme', 'geovane.enc@gmail.com', '1234', '5239282342', 'Lecionar', 'Professor', 98765432000155, '3B', 'Aula de Ciências — Animais');

-- 3. Turmas
INSERT IGNORE INTO Turma (Id_turma, codigo_turma, Ano_letivo, Turno, idProfessor, IdInstituicao) VALUES
(5, '3A', 2026, 'Matutino', 5, 1868811000171),
(6, '3B', 2026, 'Vespertino', 6, 98765432000155);

-- 7. Pranchas
INSERT IGNORE INTO Pranchas (Id_prancha, nome_prancha, descricao, StatusPrancha, professor_email, professor_nome, turma, alunos_vinculados, pictograma_ids, layout, data_criacao) VALUES
(1, 'Aula de Ciências — Animais', 'Prancha temática de alfabetização, números e animais', TRUE, 'sayanbruno@gmail.com', 'Sayan Bruno', '3A', '', '', '4x3', '2026-03-01'),
(2, 'Rotina Diária e Necessidades', 'Prancha temática de cores, frutas, legumes e vogais acentuadas', TRUE, 'sayanbruno@gmail.com', 'Sayan Bruno', '3A', '', '', '4x3', '2026-03-05'),
(3, 'Emoções e Sentimentos', 'Prancha temática de consoantes, sinais de pontuação e caracteres especiais', TRUE, 'geovane.enc@gmail.com', 'Geovane Guilherme', '3B', '', '', '3x3', '2026-03-10');

-- 8. Categorias Temáticas (CATEGORIA — Referência ARASAAC Alfabetização, Números, Cores, Frutas, Legumes e Animais)
INSERT IGNORE INTO CATEGORIA (Id_categoria, nome_categoria, URL_icone, idPranchas) VALUES
(1, 'Conjunto de Letras', 'https://static.arasaac.org/pictograms/3050/3050_500.png', 1),
(2, 'Vogais', 'https://static.arasaac.org/pictograms/39533/39533_500.png', 1),
(3, 'Consoantes', 'https://static.arasaac.org/pictograms/39535/39535_500.png', 2),
(4, 'Vogais Acentuadas', 'https://static.arasaac.org/pictograms/36740/36740_500.png', 2),
(5, 'Sinais de Pontuação', 'https://static.arasaac.org/pictograms/34629/34629_500.png', 3),
(6, 'Caracteres Especiais', 'https://static.arasaac.org/pictograms/34769/34769_500.png', 4),
(7, 'Números', 'https://static.arasaac.org/pictograms/2879/2879_500.png', 1),
(8, 'Cores', 'https://static.arasaac.org/pictograms/7075/7075_500.png', 2),
(9, 'Frutas', 'https://static.arasaac.org/pictograms/28339/28339_500.png', 2),
(10, 'Legumes', 'https://static.arasaac.org/pictograms/29131/29131_500.png', 2),
(11, 'Animais', 'https://static.arasaac.org/pictograms/8025/8025_500.png', 1);

-- 9. Pictogramas (ARASAAC — Alfabetização: Conjuntos de Letras, A a Z, Ç, Acentuadas e Caracteres Especiais)
INSERT IGNORE INTO Pictograma (Id_pictograma, nome_pictograma, Descricao_pictograma, URL_pict, DataCadastro, idCATEGORIA, personalizado, audio_url, texto_audio, prancha_nome, ativa, ordem, usos, ultimo_uso) VALUES
-- Conjuntos de Letras e Alfabetização (IDs 1 a 7)
(1, 'Alfabeto (A-Z)', 'Conjunto completo das letras do abecedário ARASAAC', 'https://static.arasaac.org/pictograms/3050/3050_500.png', '2026-03-01 08:00:00', 1, FALSE, '', 'Alfabeto de A a Z', 'Aula de Ciências — Animais', TRUE, 1, 18, '09:15 - Lucas Oliveira'),
(2, 'Vogais (A, E, I, O, U)', 'Conjunto das cinco vogais do alfabeto', 'https://static.arasaac.org/pictograms/39533/39533_500.png', '2026-03-01 08:02:00', 1, FALSE, '', 'As vogais são A, E, I, O, U', 'Aula de Ciências — Animais', TRUE, 2, 16, '10:05 - Sofia Santos'),
(3, 'Consoantes', 'Conjunto de consoantes para formação de sílabas', 'https://static.arasaac.org/pictograms/39535/39535_500.png', '2026-03-01 08:04:00', 1, FALSE, '', 'Conjunto de consoantes', 'Aula de Ciências — Animais', TRUE, 3, 12, 'Ontem - Lucas Oliveira'),
(4, 'Letras', 'Conjunto de letras para montagem de palavras', 'https://static.arasaac.org/pictograms/34361/34361_500.png', '2026-03-01 08:06:00', 1, FALSE, '', 'Vamos formar palavras com as letras', 'Aula de Ciências — Animais', TRUE, 4, 10, 'Ontem - Sofia Santos'),
(5, 'Letra Maiúscula', 'Indicador de mudança para letra maiúscula', 'https://static.arasaac.org/pictograms/39460/39460_500.png', '2026-03-01 08:08:00', 1, FALSE, '', 'Letra maiúscula', 'Rotina Diária e Necessidades', TRUE, 5, 19, '09:50 - Miguel Ferreira'),
(6, 'Números (1, 2, 3)', 'Conjunto numérico básico para alfabetização', 'https://static.arasaac.org/pictograms/2879/2879_500.png', '2026-03-01 08:10:00', 1, FALSE, '', 'Números um, dois, três', 'Rotina Diária e Necessidades', TRUE, 6, 12, '14:20 - Helena Costa'),
(7, 'Sinais de Pontuação', 'Conjunto de sinais ortográficos e de pontuação', 'https://static.arasaac.org/pictograms/34629/34629_500.png', '2026-03-01 08:12:00', 5, FALSE, '', 'Sinais de pontuação', 'Rotina Diária e Necessidades', TRUE, 7, 15, '09:30 - Lucas Oliveira'),

-- Letras de A a Z + Ç (IDs 8 a 34)
(8, 'Letra A', 'Primeira letra do alfabeto — Vogal A', 'https://static.arasaac.org/pictograms/3049/3049_500.png', '2026-03-02 08:00:00', 2, FALSE, '', 'Letra A', 'Rotina Diária e Necessidades', TRUE, 8, 22, '09:52 - Miguel Ferreira'),
(9, 'Letra B', 'Consoante B maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3061/3061_500.png', '2026-03-02 08:01:00', 3, FALSE, '', 'Letra B', 'Emoções e Sentimentos', TRUE, 9, 14, '08:40 - Lucas Oliveira'),
(10, 'Letra C', 'Consoante C maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3069/3069_500.png', '2026-03-02 08:02:00', 3, FALSE, '', 'Letra C', 'Emoções e Sentimentos', TRUE, 10, 11, 'Semana passada - Helena Costa'),
(11, 'Letra Ç', 'Consoante C-cedilha (Ç) para alfabetização em português', 'https://static.arasaac.org/pictograms/29078/29078_500.png', '2026-03-02 08:03:00', 3, FALSE, '', 'Letra C cedilha', 'Emoções e Sentimentos', TRUE, 11, 9, 'Ontem - Miguel Ferreira'),
(12, 'Letra D', 'Consoante D maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3088/3088_500.png', '2026-03-02 08:04:00', 3, FALSE, '', 'Letra D', 'Aula de Ciências — Animais', TRUE, 12, 13, '10:05 - Sofia Santos'),
(13, 'Letra E', 'Vogal E maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3096/3096_500.png', '2026-03-02 08:05:00', 2, FALSE, '', 'Letra E', 'Aula de Ciências — Animais', TRUE, 13, 17, '10:10 - Lucas Oliveira'),
(14, 'Letra F', 'Consoante F maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3101/3101_500.png', '2026-03-02 08:06:00', 3, FALSE, '', 'Letra F', 'Aula de Ciências — Animais', TRUE, 14, 8, 'Ontem - Sofia Santos'),
(15, 'Letra G', 'Consoante G maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3104/3104_500.png', '2026-03-02 08:07:00', 3, FALSE, '', 'Letra G', 'Aula de Ciências — Animais', TRUE, 15, 7, 'Ontem - Lucas Oliveira'),
(16, 'Letra H', 'Consoante H maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3112/3112_500.png', '2026-03-02 08:08:00', 3, FALSE, '', 'Letra H', 'Aula de Ciências — Animais', TRUE, 16, 6, 'Ontem - Miguel Ferreira'),
(17, 'Letra I', 'Vogal I maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3117/3117_500.png', '2026-03-02 08:09:00', 2, FALSE, '', 'Letra I', 'Aula de Ciências — Animais', TRUE, 17, 15, 'Hoje - Sofia Santos'),
(18, 'Letra J', 'Consoante J maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3119/3119_500.png', '2026-03-02 08:10:00', 3, FALSE, '', 'Letra J', 'Aula de Ciências — Animais', TRUE, 18, 5, 'Ontem - Helena Costa'),
(19, 'Letra K', 'Consoante K maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3120/3120_500.png', '2026-03-02 08:11:00', 3, FALSE, '', 'Letra K', 'Aula de Ciências — Animais', TRUE, 19, 4, 'Ontem - Lucas Oliveira'),
(20, 'Letra L', 'Consoante L maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3121/3121_500.png', '2026-03-02 08:12:00', 3, FALSE, '', 'Letra L', 'Aula de Ciências — Animais', TRUE, 20, 11, 'Hoje - Lucas Oliveira'),
(21, 'Letra M', 'Consoante M maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3125/3125_500.png', '2026-03-02 08:13:00', 3, FALSE, '', 'Letra M', 'Aula de Ciências — Animais', TRUE, 21, 12, 'Hoje - Miguel Ferreira'),
(22, 'Letra N', 'Consoante N maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3133/3133_500.png', '2026-03-02 08:14:00', 3, FALSE, '', 'Letra N', 'Aula de Ciências — Animais', TRUE, 22, 9, 'Ontem - Sofia Santos'),
(23, 'Letra O', 'Vogal O maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3136/3136_500.png', '2026-03-02 08:15:00', 2, FALSE, '', 'Letra O', 'Aula de Ciências — Animais', TRUE, 23, 16, 'Hoje - Lucas Oliveira'),
(24, 'Letra P', 'Consoante P maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3137/3137_500.png', '2026-03-02 08:16:00', 3, FALSE, '', 'Letra P', 'Aula de Ciências — Animais', TRUE, 24, 10, 'Ontem - Helena Costa'),
(25, 'Letra Q', 'Consoante Q maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3146/3146_500.png', '2026-03-02 08:17:00', 3, FALSE, '', 'Letra Q', 'Aula de Ciências — Animais', TRUE, 25, 5, 'Ontem - Lucas Oliveira'),
(26, 'Letra R', 'Consoante R maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3147/3147_500.png', '2026-03-02 08:18:00', 3, FALSE, '', 'Letra R', 'Aula de Ciências — Animais', TRUE, 26, 9, 'Hoje - Sofia Santos'),
(27, 'Letra S', 'Consoante S maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3152/3152_500.png', '2026-03-02 08:19:00', 3, FALSE, '', 'Letra S', 'Aula de Ciências — Animais', TRUE, 27, 11, 'Hoje - Sofia Santos'),
(28, 'Letra T', 'Consoante T maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3158/3158_500.png', '2026-03-02 08:20:00', 3, FALSE, '', 'Letra T', 'Aula de Ciências — Animais', TRUE, 28, 8, 'Ontem - Miguel Ferreira'),
(29, 'Letra U', 'Vogal U maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3164/3164_500.png', '2026-03-02 08:21:00', 2, FALSE, '', 'Letra U', 'Aula de Ciências — Animais', TRUE, 29, 14, 'Hoje - Lucas Oliveira'),
(30, 'Letra V', 'Consoante V maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3165/3165_500.png', '2026-03-02 08:22:00', 3, FALSE, '', 'Letra V', 'Aula de Ciências — Animais', TRUE, 30, 7, 'Ontem - Helena Costa'),
(31, 'Letra W', 'Consoante W maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3167/3167_500.png', '2026-03-02 08:23:00', 3, FALSE, '', 'Letra W', 'Aula de Ciências — Animais', TRUE, 31, 3, 'Ontem - Lucas Oliveira'),
(32, 'Letra X', 'Consoante X maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3168/3168_500.png', '2026-03-02 08:24:00', 3, FALSE, '', 'Letra X', 'Aula de Ciências — Animais', TRUE, 32, 4, 'Ontem - Sofia Santos'),
(33, 'Letra Y', 'Letra Y maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3171/3171_500.png', '2026-03-02 08:25:00', 3, FALSE, '', 'Letra Y', 'Aula de Ciências — Animais', TRUE, 33, 3, 'Ontem - Lucas Oliveira'),
(34, 'Letra Z', 'Consoante Z maiúscula ARASAAC', 'https://static.arasaac.org/pictograms/3173/3173_500.png', '2026-03-02 08:26:00', 3, FALSE, '', 'Letra Z', 'Aula de Ciências — Animais', TRUE, 34, 6, 'Ontem - Miguel Ferreira'),

-- Vogais Acentuadas (IDs 35 a 39)
(35, 'Letra Á', 'Vogal Á com acento agudo', 'https://static.arasaac.org/pictograms/36740/36740_500.png', '2026-03-03 08:00:00', 4, FALSE, '', 'Letra A com acento agudo', 'Rotina Diária e Necessidades', TRUE, 35, 6, 'Ontem - Lucas Oliveira'),
(36, 'Letra É', 'Vogal É com acento agudo', 'https://static.arasaac.org/pictograms/36744/36744_500.png', '2026-03-03 08:01:00', 4, FALSE, '', 'Letra E com acento agudo', 'Rotina Diária e Necessidades', TRUE, 36, 5, 'Ontem - Sofia Santos'),
(37, 'Letra Í', 'Vogal Í com acento agudo', 'https://static.arasaac.org/pictograms/36743/36743_500.png', '2026-03-03 08:02:00', 4, FALSE, '', 'Letra I com acento agudo', 'Rotina Diária e Necessidades', TRUE, 37, 4, 'Ontem - Miguel Ferreira'),
(38, 'Letra Ó', 'Vogal Ó com acento agudo', 'https://static.arasaac.org/pictograms/36749/36749_500.png', '2026-03-03 08:03:00', 4, FALSE, '', 'Letra O com acento agudo', 'Rotina Diária e Necessidades', TRUE, 38, 5, 'Ontem - Helena Costa'),
(39, 'Letra Ú', 'Vogal Ú com acento agudo', 'https://static.arasaac.org/pictograms/36754/36754_500.png', '2026-03-03 08:04:00', 4, FALSE, '', 'Letra U com acento agudo', 'Rotina Diária e Necessidades', TRUE, 39, 4, 'Ontem - Lucas Oliveira'),

-- Sinais de Pontuação e Caracteres Especiais (IDs 40 a 52)
(40, 'Ponto de Interrogação (?)', 'Sinal de pontuação para perguntas (?)', 'https://static.arasaac.org/pictograms/3418/3418_500.png', '2026-03-03 09:00:00', 5, FALSE, '', 'Ponto de interrogação', 'Emoções e Sentimentos', TRUE, 40, 8, 'Hoje - Sofia Santos'),
(41, 'Ponto de Exclamação (!)', 'Sinal de pontuação para admiração ou ênfase (!)', 'https://static.arasaac.org/pictograms/3417/3417_500.png', '2026-03-03 09:01:00', 5, FALSE, '', 'Ponto de exclamação', 'Emoções e Sentimentos', TRUE, 41, 7, 'Hoje - Lucas Oliveira'),
(42, 'Ponto Final (.)', 'Sinal ortográfico de ponto final (.)', 'https://static.arasaac.org/pictograms/3218/3218_500.png', '2026-03-03 09:02:00', 5, FALSE, '', 'Ponto final', 'Emoções e Sentimentos', TRUE, 42, 6, 'Ontem - Miguel Ferreira'),
(43, 'Vírgula (,)', 'Sinal de pontuação para pausa na frase (,)', 'https://static.arasaac.org/pictograms/3189/3189_500.png', '2026-03-03 09:03:00', 5, FALSE, '', 'Vírgula', 'Emoções e Sentimentos', TRUE, 43, 6, 'Ontem - Sofia Santos'),
(44, 'Dois Pontos (:)', 'Sinal ortográfico dois pontos (:)', 'https://static.arasaac.org/pictograms/3420/3420_500.png', '2026-03-03 09:04:00', 5, FALSE, '', 'Dois pontos', 'Emoções e Sentimentos', TRUE, 44, 4, 'Ontem - Helena Costa'),
(45, 'Ponto e Vírgula (;)', 'Sinal ortográfico ponto e vírgula (;)', 'https://static.arasaac.org/pictograms/3422/3422_500.png', '2026-03-03 09:05:00', 5, FALSE, '', 'Ponto e vírgula', 'Emoções e Sentimentos', TRUE, 45, 3, 'Ontem - Lucas Oliveira'),
(46, 'Hífen (-)', 'Sinal ortográfico hífen / traço de união (-)', 'https://static.arasaac.org/pictograms/3200/3200_500.png', '2026-03-03 09:06:00', 5, FALSE, '', 'Hífen', 'Emoções e Sentimentos', TRUE, 46, 5, 'Ontem - Miguel Ferreira'),
(47, 'Aspas ("")', 'Sinal ortográfico de aspas ("")', 'https://static.arasaac.org/pictograms/3190/3190_500.png', '2026-03-03 09:07:00', 5, FALSE, '', 'Aspas', 'Emoções e Sentimentos', TRUE, 47, 3, 'Ontem - Sofia Santos'),
(48, 'Parênteses ( )', 'Sinal gráfico de parênteses ( )', 'https://static.arasaac.org/pictograms/3416/3416_500.png', '2026-03-03 09:08:00', 6, FALSE, '', 'Parênteses', 'Emoções e Sentimentos', TRUE, 48, 3, 'Ontem - Lucas Oliveira'),
(49, 'Arroba (@)', 'Caractere especial arroba (@)', 'https://static.arasaac.org/pictograms/3177/3177_500.png', '2026-03-03 09:09:00', 6, FALSE, '', 'Arroba', 'Emoções e Sentimentos', TRUE, 49, 4, 'Ontem - Helena Costa'),
(50, 'Cerquilha / Cardinal (#)', 'Caractere especial cardinal / jogo da velha (#)', 'https://static.arasaac.org/pictograms/5095/5095_500.png', '2026-03-03 09:10:00', 6, FALSE, '', 'Sinal de cardinal', 'Emoções e Sentimentos', TRUE, 50, 3, 'Ontem - Lucas Oliveira'),
(51, 'Sinal de Mais (+)', 'Caractere especial de adição / mais (+)', 'https://static.arasaac.org/pictograms/3220/3220_500.png', '2026-03-03 09:11:00', 6, FALSE, '', 'Sinal de mais', 'Emoções e Sentimentos', TRUE, 51, 5, 'Hoje - Miguel Ferreira'),
(52, 'Sinal de Igual (=)', 'Caractere especial de igualdade (=)', 'https://static.arasaac.org/pictograms/3423/3423_500.png', '2026-03-03 09:12:00', 6, FALSE, '', 'Sinal de igual', 'Emoções e Sentimentos', TRUE, 52, 5, 'Hoje - Sofia Santos'),

-- Números (IDs 53 a 64 — Categoria 7: Números)
(53, 'Número 0 (Zero)', 'Algarismo zero — ARASAAC', 'https://static.arasaac.org/pictograms/6972/6972_500.png', '2026-03-04 08:00:00', 7, FALSE, '', 'Zero', 'Aula de Ciências — Animais', TRUE, 53, 8, 'Hoje - Lucas Oliveira'),
(54, 'Número 1 (Um)', 'Algarismo um — ARASAAC', 'https://static.arasaac.org/pictograms/2627/2627_500.png', '2026-03-04 08:01:00', 7, FALSE, '', 'Número um', 'Aula de Ciências — Animais', TRUE, 54, 14, 'Hoje - Sofia Santos'),
(55, 'Número 2 (Dois)', 'Algarismo dois — ARASAAC', 'https://static.arasaac.org/pictograms/2628/2628_500.png', '2026-03-04 08:02:00', 7, FALSE, '', 'Número dois', 'Aula de Ciências — Animais', TRUE, 55, 12, 'Hoje - Miguel Ferreira'),
(56, 'Número 3 (Três)', 'Algarismo três — ARASAAC', 'https://static.arasaac.org/pictograms/2629/2629_500.png', '2026-03-04 08:03:00', 7, FALSE, '', 'Número três', 'Aula de Ciências — Animais', TRUE, 56, 11, 'Hoje - Helena Costa'),
(57, 'Número 4 (Quatro)', 'Algarismo quatro — ARASAAC', 'https://static.arasaac.org/pictograms/2630/2630_500.png', '2026-03-04 08:04:00', 7, FALSE, '', 'Número quatro', 'Aula de Ciências — Animais', TRUE, 57, 9, 'Ontem - Lucas Oliveira'),
(58, 'Número 5 (Cinco)', 'Algarismo cinco — ARASAAC', 'https://static.arasaac.org/pictograms/2631/2631_500.png', '2026-03-04 08:05:00', 7, FALSE, '', 'Número cinco', 'Aula de Ciências — Animais', TRUE, 58, 10, 'Ontem - Sofia Santos'),
(59, 'Número 6 (Seis)', 'Algarismo seis — ARASAAC', 'https://static.arasaac.org/pictograms/2632/2632_500.png', '2026-03-04 08:06:00', 7, FALSE, '', 'Número seis', 'Aula de Ciências — Animais', TRUE, 59, 7, 'Ontem - Miguel Ferreira'),
(60, 'Número 7 (Sete)', 'Algarismo sete — ARASAAC', 'https://static.arasaac.org/pictograms/2633/2633_500.png', '2026-03-04 08:07:00', 7, FALSE, '', 'Número sete', 'Aula de Ciências — Animais', TRUE, 60, 8, 'Ontem - Helena Costa'),
(61, 'Número 8 (Oito)', 'Algarismo oito — ARASAAC', 'https://static.arasaac.org/pictograms/2634/2634_500.png', '2026-03-04 08:08:00', 7, FALSE, '', 'Número oito', 'Aula de Ciências — Animais', TRUE, 61, 6, 'Ontem - Lucas Oliveira'),
(62, 'Número 9 (Nove)', 'Algarismo nove — ARASAAC', 'https://static.arasaac.org/pictograms/2635/2635_500.png', '2026-03-04 08:09:00', 7, FALSE, '', 'Número nove', 'Aula de Ciências — Animais', TRUE, 62, 6, 'Ontem - Sofia Santos'),
(63, 'Número 10 (Dez)', 'Número dez — ARASAAC', 'https://static.arasaac.org/pictograms/7025/7025_500.png', '2026-03-04 08:10:00', 7, FALSE, '', 'Número dez', 'Aula de Ciências — Animais', TRUE, 63, 13, 'Hoje - Lucas Oliveira'),
(64, 'Número 100 (Cem)', 'Centena cem — ARASAAC', 'https://static.arasaac.org/pictograms/29256/29256_500.png', '2026-03-04 08:11:00', 7, FALSE, '', 'Número cem', 'Aula de Ciências — Animais', TRUE, 64, 5, 'Ontem - Miguel Ferreira'),

-- Cores (IDs 65 a 74 — Categoria 8: Cores)
(65, 'Cor Vermelho', 'Mancha de tinta da cor vermelha — ARASAAC', 'https://static.arasaac.org/pictograms/2808/2808_500.png', '2026-03-04 09:00:00', 8, FALSE, '', 'Cor vermelha', 'Rotina Diária e Necessidades', TRUE, 65, 15, 'Hoje - Sofia Santos'),
(66, 'Cor Azul', 'Mancha de tinta da cor azul — ARASAAC', 'https://static.arasaac.org/pictograms/4869/4869_500.png', '2026-03-04 09:01:00', 8, FALSE, '', 'Cor azul', 'Rotina Diária e Necessidades', TRUE, 66, 17, 'Hoje - Lucas Oliveira'),
(67, 'Cor Amarelo', 'Mancha de tinta da cor amarela — ARASAAC', 'https://static.arasaac.org/pictograms/2648/2648_500.png', '2026-03-04 09:02:00', 8, FALSE, '', 'Cor amarela', 'Rotina Diária e Necessidades', TRUE, 67, 14, 'Hoje - Miguel Ferreira'),
(68, 'Cor Verde', 'Mancha de tinta da cor verde — ARASAAC', 'https://static.arasaac.org/pictograms/4887/4887_500.png', '2026-03-04 09:03:00', 8, FALSE, '', 'Cor verde', 'Rotina Diária e Necessidades', TRUE, 68, 12, 'Hoje - Helena Costa'),
(69, 'Cor Laranja', 'Mancha de tinta da cor laranja — ARASAAC', 'https://static.arasaac.org/pictograms/2888/2888_500.png', '2026-03-04 09:04:00', 8, FALSE, '', 'Cor laranja', 'Rotina Diária e Necessidades', TRUE, 69, 9, 'Ontem - Sofia Santos'),
(70, 'Cor Roxo', 'Mancha de tinta da cor roxa — ARASAAC', 'https://static.arasaac.org/pictograms/2907/2907_500.png', '2026-03-04 09:05:00', 8, FALSE, '', 'Cor roxa', 'Rotina Diária e Necessidades', TRUE, 70, 8, 'Ontem - Lucas Oliveira'),
(71, 'Cor Rosa', 'Mancha de tinta da cor rosa — ARASAAC', 'https://static.arasaac.org/pictograms/3151/3151_500.png', '2026-03-04 09:06:00', 8, FALSE, '', 'Cor rosa', 'Rotina Diária e Necessidades', TRUE, 71, 11, 'Hoje - Sofia Santos'),
(72, 'Cor Marrom', 'Mancha de tinta da cor marrom / castanho — ARASAAC', 'https://static.arasaac.org/pictograms/2923/2923_500.png', '2026-03-04 09:07:00', 8, FALSE, '', 'Cor marrom', 'Rotina Diária e Necessidades', TRUE, 72, 6, 'Ontem - Miguel Ferreira'),
(73, 'Cor Preto', 'Mancha de tinta da cor preta — ARASAAC', 'https://static.arasaac.org/pictograms/2886/2886_500.png', '2026-03-04 09:08:00', 8, FALSE, '', 'Cor preta', 'Rotina Diária e Necessidades', TRUE, 73, 7, 'Ontem - Helena Costa'),
(74, 'Cor Branco', 'Mancha de tinta da cor branca — ARASAAC', 'https://static.arasaac.org/pictograms/8043/8043_500.png', '2026-03-04 09:09:00', 8, FALSE, '', 'Cor branca', 'Rotina Diária e Necessidades', TRUE, 74, 8, 'Ontem - Lucas Oliveira'),

-- Frutas (IDs 75 a 83 — Categoria 9: Frutas)
(75, 'Maçã', 'Fruta maçã vermelha — ARASAAC', 'https://static.arasaac.org/pictograms/2462/2462_500.png', '2026-03-04 10:00:00', 9, FALSE, '', 'Eu quero comer maçã', 'Rotina Diária e Necessidades', TRUE, 75, 19, 'Hoje - Lucas Oliveira'),
(76, 'Banana', 'Fruta banana amarela — ARASAAC', 'https://static.arasaac.org/pictograms/2530/2530_500.png', '2026-03-04 10:01:00', 9, FALSE, '', 'Eu quero comer banana', 'Rotina Diária e Necessidades', TRUE, 76, 21, 'Hoje - Miguel Ferreira'),
(77, 'Uvas', 'Cacho de uvas — ARASAAC', 'https://static.arasaac.org/pictograms/3247/3247_500.png', '2026-03-04 10:02:00', 9, FALSE, '', 'Eu gosto de uva', 'Rotina Diária e Necessidades', TRUE, 77, 13, 'Hoje - Sofia Santos'),
(78, 'Morango', 'Fruta morango vermelho — ARASAAC', 'https://static.arasaac.org/pictograms/2400/2400_500.png', '2026-03-04 10:03:00', 9, FALSE, '', 'Eu gosto de morango', 'Rotina Diária e Necessidades', TRUE, 78, 16, 'Hoje - Helena Costa'),
(79, 'Melancia', 'Fatia de melancia — ARASAAC', 'https://static.arasaac.org/pictograms/2557/2557_500.png', '2026-03-04 10:04:00', 9, FALSE, '', 'Quero melancia', 'Rotina Diária e Necessidades', TRUE, 79, 12, 'Ontem - Lucas Oliveira'),
(80, 'Abacaxi', 'Fruta abacaxi / ananás — ARASAAC', 'https://static.arasaac.org/pictograms/2525/2525_500.png', '2026-03-04 10:05:00', 9, FALSE, '', 'Abacaxi doce', 'Rotina Diária e Necessidades', TRUE, 80, 9, 'Ontem - Sofia Santos'),
(81, 'Pera', 'Fruta pera verde — ARASAAC', 'https://static.arasaac.org/pictograms/2561/2561_500.png', '2026-03-04 10:06:00', 9, FALSE, '', 'Quero comer pera', 'Rotina Diária e Necessidades', TRUE, 81, 8, 'Ontem - Miguel Ferreira'),
(82, 'Manga', 'Fruta manga madura — ARASAAC', 'https://static.arasaac.org/pictograms/16813/16813_500.png', '2026-03-04 10:07:00', 9, FALSE, '', 'Eu gosto de manga', 'Rotina Diária e Necessidades', TRUE, 82, 11, 'Hoje - Helena Costa'),
(83, 'Limão', 'Fruta cítrica limão — ARASAAC', 'https://static.arasaac.org/pictograms/3022/3022_500.png', '2026-03-04 10:08:00', 9, FALSE, '', 'Limão azedo', 'Rotina Diária e Necessidades', TRUE, 83, 6, 'Ontem - Lucas Oliveira'),

-- Legumes e Verduras (IDs 84 a 93 — Categoria 10: Legumes)
(84, 'Cenoura', 'Legume cenoura laranja — ARASAAC', 'https://static.arasaac.org/pictograms/2619/2619_500.png', '2026-03-04 11:00:00', 10, FALSE, '', 'Cenoura no almoço', 'Rotina Diária e Necessidades', TRUE, 84, 14, 'Hoje - Sofia Santos'),
(85, 'Batata', 'Legume batata — ARASAAC', 'https://static.arasaac.org/pictograms/2503/2503_500.png', '2026-03-04 11:01:00', 10, FALSE, '', 'Eu gosto de batata', 'Rotina Diária e Necessidades', TRUE, 85, 18, 'Hoje - Lucas Oliveira'),
(86, 'Tomate', 'Tomate vermelho — ARASAAC', 'https://static.arasaac.org/pictograms/2594/2594_500.png', '2026-03-04 11:02:00', 10, FALSE, '', 'Salada de tomate', 'Rotina Diária e Necessidades', TRUE, 86, 12, 'Hoje - Miguel Ferreira'),
(87, 'Alface', 'Verdura alface verde — ARASAAC', 'https://static.arasaac.org/pictograms/2446/2446_500.png', '2026-03-04 11:03:00', 10, FALSE, '', 'Folha de alface', 'Rotina Diária e Necessidades', TRUE, 87, 9, 'Ontem - Helena Costa'),
(88, 'Brócolis', 'Verdura brócolis — ARASAAC', 'https://static.arasaac.org/pictograms/23853/23853_500.png', '2026-03-04 11:04:00', 10, FALSE, '', 'Eu como brócolis', 'Rotina Diária e Necessidades', TRUE, 88, 10, 'Ontem - Sofia Santos'),
(89, 'Cebola', 'Legume cebola — ARASAAC', 'https://static.arasaac.org/pictograms/2323/2323_500.png', '2026-03-04 11:05:00', 10, FALSE, '', 'Cebola', 'Rotina Diária e Necessidades', TRUE, 89, 5, 'Ontem - Lucas Oliveira'),
(90, 'Abóbora', 'Legume abóbora / jerimum — ARASAAC', 'https://static.arasaac.org/pictograms/2679/2679_500.png', '2026-03-04 11:06:00', 10, FALSE, '', 'Abóbora cozida', 'Rotina Diária e Necessidades', TRUE, 90, 8, 'Ontem - Miguel Ferreira'),
(91, 'Milho', 'Espiga de milho verde — ARASAAC', 'https://static.arasaac.org/pictograms/4879/4879_500.png', '2026-03-04 11:07:00', 10, FALSE, '', 'Eu gosto de milho', 'Rotina Diária e Necessidades', TRUE, 91, 13, 'Hoje - Helena Costa'),
(92, 'Pepino', 'Legume pepino verde — ARASAAC', 'https://static.arasaac.org/pictograms/2847/2847_500.png', '2026-03-04 11:08:00', 10, FALSE, '', 'Salada de pepino', 'Rotina Diária e Necessidades', TRUE, 92, 6, 'Ontem - Sofia Santos'),
(93, 'Feijão', 'Grãos de feijão — ARASAAC', 'https://static.arasaac.org/pictograms/3294/3294_500.png', '2026-03-04 11:09:00', 10, FALSE, '', 'Arroz com feijão', 'Rotina Diária e Necessidades', TRUE, 93, 17, 'Hoje - Miguel Ferreira'),

-- Animais (IDs 94 a 105 — Categoria 11: Animais)
(94, 'Cachorro', 'Animal doméstico cachorro — ARASAAC', 'https://static.arasaac.org/pictograms/7201/7201_500.png', '2026-03-04 12:00:00', 11, FALSE, '', 'Eu vejo o cachorro', 'Aula de Ciências — Animais', TRUE, 94, 24, 'Hoje - Lucas Oliveira'),
(95, 'Gato', 'Animal doméstico gato — ARASAAC', 'https://static.arasaac.org/pictograms/7114/7114_500.png', '2026-03-04 12:01:00', 11, FALSE, '', 'Eu gosto do gato', 'Aula de Ciências — Animais', TRUE, 95, 20, 'Hoje - Sofia Santos'),
(96, 'Leão', 'Animal selvagem leão — ARASAAC', 'https://static.arasaac.org/pictograms/25187/25187_500.png', '2026-03-04 12:02:00', 11, FALSE, '', 'O leão ruge forte', 'Aula de Ciências — Animais', TRUE, 96, 15, 'Hoje - Miguel Ferreira'),
(97, 'Elefante', 'Animal selvagem elefante — ARASAAC', 'https://static.arasaac.org/pictograms/2372/2372_500.png', '2026-03-04 12:03:00', 11, FALSE, '', 'O elefante tem tromba grande', 'Aula de Ciências — Animais', TRUE, 97, 13, 'Hoje - Helena Costa'),
(98, 'Macaco', 'Animal macaco — ARASAAC', 'https://static.arasaac.org/pictograms/2477/2477_500.png', '2026-03-04 12:04:00', 11, FALSE, '', 'O macaco pula na árvore', 'Aula de Ciências — Animais', TRUE, 98, 16, 'Hoje - Lucas Oliveira'),
(99, 'Cavalo', 'Animal cavalo — ARASAAC', 'https://static.arasaac.org/pictograms/2294/2294_500.png', '2026-03-04 12:05:00', 11, FALSE, '', 'O cavalo corre no campo', 'Aula de Ciências — Animais', TRUE, 99, 12, 'Ontem - Sofia Santos'),
(100, 'Vaca', 'Animal da fazenda vaca — ARASAAC', 'https://static.arasaac.org/pictograms/2609/2609_500.png', '2026-03-04 12:06:00', 11, FALSE, '', 'A vaca dá leite', 'Aula de Ciências — Animais', TRUE, 100, 11, 'Ontem - Miguel Ferreira'),
(101, 'Pássaro', 'Ave pássaro — ARASAAC', 'https://static.arasaac.org/pictograms/2490/2490_500.png', '2026-03-04 12:07:00', 11, FALSE, '', 'O pássaro canta e voa', 'Aula de Ciências — Animais', TRUE, 101, 14, 'Hoje - Sofia Santos'),
(102, 'Peixe', 'Animal aquático peixe — ARASAAC', 'https://static.arasaac.org/pictograms/2520/2520_500.png', '2026-03-04 12:08:00', 11, FALSE, '', 'O peixe nada na água', 'Aula de Ciências — Animais', TRUE, 102, 13, 'Hoje - Lucas Oliveira'),
(103, 'Tartaruga', 'Animal tartaruga — ARASAAC', 'https://static.arasaac.org/pictograms/26503/26503_500.png', '2026-03-04 12:09:00', 11, FALSE, '', 'A tartaruga anda devagar', 'Aula de Ciências — Animais', TRUE, 103, 10, 'Ontem - Helena Costa'),
(104, 'Coelho', 'Animal coelho — ARASAAC', 'https://static.arasaac.org/pictograms/2351/2351_500.png', '2026-03-04 12:10:00', 11, FALSE, '', 'O coelho come cenoura', 'Aula de Ciências — Animais', TRUE, 104, 15, 'Hoje - Sofia Santos'),
(105, 'Borboleta', 'Inseto borboleta colorida — ARASAAC', 'https://static.arasaac.org/pictograms/26200/26200_500.png', '2026-03-04 12:11:00', 11, FALSE, '', 'A borboleta voa no jardim', 'Aula de Ciências — Animais', TRUE, 105, 12, 'Hoje - Lucas Oliveira');

-- 10. Sessões de Uso de Prancha (1 a 10, com datas dinâmicas nos últimos 30 dias para a Consulta 17 e Sessão 10 para Consulta 9)
-- Nota: Os alunos 5 (Arthur) e 6 (Laura) ficam sem sessão para aparecerem na Consulta 15!
INSERT IGNORE INTO Sessao_Uso_Prancha (Id_sessao, idAluno, idPrancha, Data_hora_inicio, Data_hora_fim) VALUES
(1, 1, 1, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 15 DAY), INTERVAL 18 MINUTE)),
(2, 2, 1, DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL 22 MINUTE)),
(3, 3, 2, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 10 DAY), INTERVAL 15 MINUTE)),
(4, 1, 2, DATE_SUB(NOW(), INTERVAL 8 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 8 DAY), INTERVAL 25 MINUTE)),
(5, 4, 2, DATE_SUB(NOW(), INTERVAL 6 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL 12 MINUTE)),
(6, 2, 3, DATE_SUB(NOW(), INTERVAL 5 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL 20 MINUTE)),
(7, 3, 2, DATE_SUB(NOW(), INTERVAL 3 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL 19 MINUTE)),
(8, 1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL 24 MINUTE)),
(9, 2, 1, DATE_SUB(NOW(), INTERVAL 1 DAY),  DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL 16 MINUTE)),
(10, 1, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 HOUR), INTERVAL 28 MINUTE));

-- 11. Histórico de Interação com Cartão (Inclui múltiplos toques na Sessão 10 para Consulta 9 e cálculo de tempo na Consulta 13)
INSERT IGNORE INTO Historico_Interacao_Cartao (id_interacao_aluno, idSessao_Uso_Prancha, idPictograma, tipo_toque, toque_com_audio, times_toque, tempo_resposta) VALUES
(1, 1, 1, 'Toque Único', TRUE,  '2026-10-25 08:10:00', '2026-10-25 08:10:02'),
(2, 1, 5, 'Toque Único', TRUE,  '2026-10-25 08:12:10', '2026-10-25 08:12:13'),
(3, 2, 2, 'Toque Único', TRUE,  '2026-10-28 09:05:00', '2026-10-28 09:05:02'),
(4, 2, 12, 'Duplo Toque', TRUE, '2026-10-28 09:08:20', '2026-10-28 09:08:24'),
(5, 3, 5, 'Toque Longo', TRUE,  '2026-10-30 10:00:00', '2026-10-30 10:00:05'),
(6, 3, 8, 'Toque Longo', TRUE,  '2026-10-30 10:04:00', '2026-10-30 10:04:06'),
(7, 4, 7, 'Toque Único', TRUE,  '2026-11-02 08:30:00', '2026-11-02 08:30:02'),
(8, 5, 6, 'Toque Único', FALSE, '2026-11-04 14:15:00', '2026-11-04 14:15:04'),
(9, 6, 9, 'Toque Único', TRUE,  '2026-11-05 09:20:00', '2026-11-05 09:20:02'),
(10, 7, 5, 'Toque Longo', TRUE, '2026-11-07 10:10:00', '2026-11-07 10:10:05'),
(11, 8, 1, 'Toque Único', TRUE, '2026-11-08 08:45:00', '2026-11-08 08:45:02'),
(12, 9, 2, 'Duplo Toque', FALSE,'2026-11-09 09:30:00', '2026-11-09 09:30:03'),
-- Toques detalhados da Sessão 10 (Consulta 9: WHERE h.idSessao_Uso_Prancha = 10)
(13, 10, 1, 'Toque Único', TRUE,  '2026-11-11 08:05:10', '2026-11-11 08:05:12'),
(14, 10, 2, 'Toque Único', TRUE,  '2026-11-11 08:07:25', '2026-11-11 08:07:27'),
(15, 10, 5, 'Toque Longo', TRUE,  '2026-11-11 08:12:00', '2026-11-11 08:12:04'),
(16, 10, 9, 'Duplo Toque', FALSE, '2026-11-11 08:18:40', '2026-11-11 08:18:43'),
(17, 10, 12, 'Toque Único', TRUE, '2026-11-11 08:24:15', '2026-11-11 08:24:17');

-- 12. Interações de Professores/Dispositivos com Pranchas (Consulta 10)
INSERT IGNORE INTO Interacao (Id_interacao, idProfessor, idPranchas, dispositivo, dataHora) VALUES
(1, 1, 1, 'Tablet Samsung Galaxy Tab A8 (Sala AEE)', '2026-11-09 07:50:00'),
(2, 1, 2, 'Notebook Dell Latitude 3420', '2026-11-10 08:15:00'),
(3, 2, 3, 'iPad Escolar 10ª Geração (Sala 3B)', '2026-11-10 13:40:00'),
(4, 3, 4, 'Desktop Secretaria Pedagógica', '2026-11-10 16:10:00'),
(5, 1, 1, 'Tablet Samsung Galaxy Tab A8 (Sala AEE)', '2026-11-11 07:55:00');


-- ============================================================================
-- AS 20 CONSULTAS SQL FOCO DO PROJETO CSA
-- ============================================================================

-- 1. Listagem de alunos com nível cognitivo e turma
SELECT 
    Id_aluno,
    nome,
    matricula,
    NivelCognitivo,
    idTurma
FROM Aluno
ORDER BY nome ASC;

-- 2. Professores vinculados a instituições específicas (IN)
SELECT 
    p.Id_professor,
    p.matricula_professor,
    p.funcao,
    p.cargo,
    i.Nome_instituicao,
    i.Municipio
FROM Professor p
INNER JOIN Instituicao i ON p.idInstituicao = i.CNPJ
WHERE i.CNPJ IN (1868811000171, 98765432000155);

-- 3. Alunos acompanhados por suas turmas, turnos e professores
SELECT 
    a.nome AS nome_aluno,
    a.matricula,
    t.Ano_letivo,
    t.Turno,
    p.funcao AS cargo_docente
FROM Aluno a
INNER JOIN Turma t ON a.idTurma = t.Id_turma
INNER JOIN Professor p ON t.idProfessor = p.Id_professor;

-- 4. Responsáveis e situação do aceite de termos de uso
SELECT 
    r.nome_parente,
    r.Grau_parentesco,
    r.telefone,
    a.nome AS nome_aluno,
    t.Aceite,
    t.dataAceite,
    t.VersaoTermos
FROM Termos t
INNER JOIN Responsavel r ON t.idResponsavel = r.Id_responsavel
INNER JOIN Aluno a ON t.idAluno = a.Id_aluno;

-- 5. Alunos com termos pendentes ou não aceitos
SELECT 
    a.Id_aluno,
    a.nome AS nome_aluno,
    r.nome_parente,
    r.email AS email_responsavel,
    t.Aceite
FROM Aluno a
LEFT JOIN Termos t ON a.Id_aluno = t.idAluno
LEFT JOIN Responsavel r ON t.idResponsavel = r.Id_responsavel
WHERE t.Aceite IS NULL OR t.Aceite = FALSE;

-- 6. Pictogramas disponíveis organizados por categoria
SELECT 
    c.nome_categoria,
    p.nome_pictograma,
    p.Descricao_pictograma,
    p.URL_pict,
    p.DataCadastro
FROM Pictograma p
INNER JOIN CATEGORIA c ON p.idCATEGORIA = c.Id_categoria
ORDER BY c.nome_categoria, p.nome_pictograma;

-- 7. Pranchas ativas (com sessões registradas) vinculadas às suas categorias temáticas (SOME)
SELECT 
    pr.Id_prancha,
    pr.nome_prancha,
    pr.descricao,
    c.nome_categoria,
    c.URL_icone
FROM Pranchas pr
INNER JOIN CATEGORIA c ON c.idPranchas = pr.Id_prancha
WHERE pr.StatusPrancha = TRUE
  AND pr.Id_prancha = SOME (
      SELECT idPrancha
      FROM Sessao_Uso_Prancha
  );

-- 8. Histórico de sessões de uso realizadas por aluno com duração acima de alguma sessão da prancha 2 (ANY)
SELECT 
    s.Id_sessao,
    a.nome AS nome_aluno,
    pr.nome_prancha,
    s.Data_hora_inicio,
    s.Data_hora_fim,
    TIMESTAMPDIFF(MINUTE, s.Data_hora_inicio, s.Data_hora_fim) AS duracao_minutos
FROM Sessao_Uso_Prancha s
INNER JOIN Aluno a ON s.idAluno = a.Id_aluno
INNER JOIN Pranchas pr ON s.idPrancha = pr.Id_prancha
WHERE TIMESTAMPDIFF(MINUTE, s.Data_hora_inicio, s.Data_hora_fim) > ANY (
    SELECT TIMESTAMPDIFF(MINUTE, Data_hora_inicio, Data_hora_fim)
    FROM Sessao_Uso_Prancha
    WHERE idPrancha = 2
)
ORDER BY s.Data_hora_inicio DESC;

-- 9. Detalhamento dos toques e pictogramas selecionados em uma sessão
SELECT 
    h.id_interacao_aluno,
    h.idSessao_Uso_Prancha,
    pic.nome_pictograma,
    h.tipo_toque,
    h.toque_com_audio,
    h.times_toque,
    h.tempo_resposta
FROM Historico_Interacao_Cartao h
INNER JOIN Pictograma pic ON h.idPictograma = pic.Id_pictograma
WHERE h.idSessao_Uso_Prancha = 15
ORDER BY h.times_toque ASC;

-- 10. Dispositivos utilizados pelos professores para editar/interagir com pranchas
SELECT 
    p.matricula_professor,
    pr.nome_prancha,
    i.dispositivo,
    i.dataHora
FROM Interacao i
INNER JOIN Professor p ON i.idProfessor = p.Id_professor
INNER JOIN Pranchas pr ON i.idPranchas = pr.Id_prancha
ORDER BY i.dataHora DESC;

-- 11. Quantidade de alunos distribuídos por nível cognitivo
SELECT 
    NivelCognitivo,
    COUNT(Id_aluno) AS total_alunos
FROM Aluno
GROUP BY NivelCognitivo
ORDER BY total_alunos DESC;

-- 12. Ranking dos pictogramas mais utilizados pelos alunos (HAVING)
SELECT 
    pic.Id_pictograma,
    pic.nome_pictograma,
    c.nome_categoria,
    COUNT(h.id_interacao_aluno) AS total_toques
FROM Historico_Interacao_Cartao h
INNER JOIN Pictograma pic ON h.idPictograma = pic.Id_pictograma
INNER JOIN CATEGORIA c ON pic.idCATEGORIA = c.Id_categoria
GROUP BY pic.Id_pictograma, pic.nome_pictograma, c.nome_categoria
HAVING COUNT(h.id_interacao_aluno) >= 2
ORDER BY total_toques DESC
LIMIT 10;

-- 13. Média e soma de tempo de resposta dos alunos por tipo de toque
SELECT 
    tipo_toque,
    toque_com_audio,
    COUNT(*) AS total_interacoes,
    SUM(TIME_TO_SEC(TIMEDIFF(tempo_resposta, times_toque))) AS soma_segundos_resposta,
    AVG(TIME_TO_SEC(TIMEDIFF(tempo_resposta, times_toque))) AS media_segundos_resposta
FROM Historico_Interacao_Cartao
GROUP BY tipo_toque, toque_com_audio;

-- 14. Engajamento por prancha (total de sessões e soma de minutos de uso)
SELECT 
    pr.Id_prancha,
    pr.nome_prancha,
    COUNT(s.Id_sessao) AS total_sessoes,
    COALESCE(SUM(TIMESTAMPDIFF(MINUTE, s.Data_hora_inicio, s.Data_hora_fim)), 0) AS soma_minutos_uso
FROM Pranchas pr
LEFT JOIN Sessao_Uso_Prancha s ON pr.Id_prancha = s.idPrancha
GROUP BY pr.Id_prancha, pr.nome_prancha
ORDER BY total_sessoes DESC;

-- 15. Alunos que nunca participaram de nenhuma sessão de uso (NOT IN)
SELECT 
    a.Id_aluno,
    a.nome,
    a.matricula,
    t.Turno
FROM Aluno a
INNER JOIN Turma t ON a.idTurma = t.Id_turma
WHERE a.Id_aluno NOT IN (
    SELECT DISTINCT s.idAluno
    FROM Sessao_Uso_Prancha s
);

-- 16. Total de turmas e alunos gerenciados por cada professor
SELECT 
    p.Id_professor,
    p.matricula_professor,
    COUNT(DISTINCT t.Id_turma) AS total_turmas,
    COUNT(a.Id_aluno) AS total_alunos
FROM Professor p
LEFT JOIN Turma t ON p.Id_professor = t.idProfessor
LEFT JOIN Aluno a ON t.Id_turma = a.idTurma
GROUP BY p.Id_professor, p.matricula_professor;

-- 17. Frequência de sessões de uso realizadas nos últimos 30 dias
SELECT 
    DATE(Data_hora_inicio) AS data_sessao,
    COUNT(Id_sessao) AS quantidade_sessoes
FROM Sessao_Uso_Prancha
WHERE Data_hora_inicio >= DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY)
GROUP BY DATE(Data_hora_inicio)
ORDER BY data_sessao DESC;

-- 18. Alunos com maior volume de interações sonoras (HAVING + ALL)
SELECT 
    a.Id_aluno,
    a.nome AS nome_aluno,
    COUNT(h.id_interacao_aluno) AS interacoes_com_audio
FROM Aluno a
INNER JOIN Sessao_Uso_Prancha s ON a.Id_aluno = s.idAluno
INNER JOIN Historico_Interacao_Cartao h ON s.Id_sessao = h.idSessao_Uso_Prancha
WHERE h.toque_com_audio = TRUE
GROUP BY a.Id_aluno, a.nome
HAVING COUNT(h.id_interacao_aluno) >= ALL (
    SELECT COUNT(h2.id_interacao_aluno)
    FROM Sessao_Uso_Prancha s2
    INNER JOIN Historico_Interacao_Cartao h2 ON s2.Id_sessao = h2.idSessao_Uso_Prancha
    WHERE h2.toque_com_audio = TRUE
    GROUP BY s2.idAluno
)
ORDER BY interacoes_com_audio DESC;

-- 19. Densidade institucional: turmas e municípios atendidos
SELECT 
    i.Nome_instituicao,
    i.Municipio,
    COUNT(DISTINCT t.Id_turma) AS total_turmas,
    COUNT(DISTINCT p.Id_professor) AS total_professores
FROM Instituicao i
LEFT JOIN Turma t ON i.CNPJ = t.IdInstituicao
LEFT JOIN Professor p ON i.CNPJ = p.idInstituicao
GROUP BY i.CNPJ, i.Nome_instituicao, i.Municipio;

-- 20. Auditoria completa de sessões por aluno com contagem de toques
SELECT 
    s.Id_sessao,
    a.nome AS aluno,
    pr.nome_prancha,
    s.Data_hora_inicio,
    COUNT(h.id_interacao_aluno) AS total_toques_registrados,
    MAX(h.times_toque) AS ultimo_toque
FROM Sessao_Uso_Prancha s
INNER JOIN Aluno a ON s.idAluno = a.Id_aluno
INNER JOIN Pranchas pr ON s.idPrancha = pr.Id_prancha
LEFT JOIN Historico_Interacao_Cartao h ON s.Id_sessao = h.idSessao_Uso_Prancha
GROUP BY s.Id_sessao, a.nome, pr.nome_prancha, s.Data_hora_inicio
ORDER BY s.Id_sessao DESC;
