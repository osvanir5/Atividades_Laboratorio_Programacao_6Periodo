-- =====================================================================
--  Biblioteca Comunitária "Conhecimento para Todos"
--  Script de criação do banco de dados - Entrega 2 (MySQL 8+)
--  Inclui tabela de empréstimos para o desafio extra.
-- =====================================================================

DROP DATABASE IF EXISTS biblioteca_db;
CREATE DATABASE biblioteca_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE biblioteca_db;

-- ---------------------------------------------------------------------
-- Tabela usuario: funcionários e voluntários com acesso ao sistema
-- A coluna senha guarda o HASH PBKDF2-HMAC-SHA256 (nunca a senha pura)
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id     INT          NOT NULL AUTO_INCREMENT,
    nome   VARCHAR(100) NOT NULL,
    email  VARCHAR(100) NOT NULL,
    senha  VARCHAR(255) NOT NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Tabela livro: acervo da biblioteca
-- ---------------------------------------------------------------------
CREATE TABLE livro (
    id              INT          NOT NULL AUTO_INCREMENT,
    titulo          VARCHAR(150) NOT NULL,
    autor           VARCHAR(100) NOT NULL,
    editora         VARCHAR(100) NOT NULL,
    ano_publicacao  INT          NOT NULL,
    isbn            VARCHAR(20)  NOT NULL,
    quantidade      INT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_livro PRIMARY KEY (id),
    CONSTRAINT uk_livro_isbn UNIQUE (isbn),
    CONSTRAINT ck_livro_quantidade CHECK (quantidade >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Tabela emprestimo: registro de empréstimos e devoluções
-- ---------------------------------------------------------------------
CREATE TABLE emprestimo (
    id                       INT          NOT NULL AUTO_INCREMENT,
    livro_id                 INT          NOT NULL,
    usuario_id               INT          NOT NULL,
    data_emprestimo          DATE         NOT NULL,
    data_prevista_devolucao  DATE         NOT NULL,
    data_efetiva_devolucao   DATE         NULL,
    situacao                 VARCHAR(20)  NOT NULL DEFAULT 'ATIVO',
    CONSTRAINT pk_emprestimo PRIMARY KEY (id),
    CONSTRAINT fk_emprestimo_livro FOREIGN KEY (livro_id) REFERENCES livro (id),
    CONSTRAINT fk_emprestimo_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT ck_emprestimo_situacao CHECK (situacao IN ('ATIVO', 'DEVOLVIDO', 'ATRASADO'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Usuários iniciais (senhas para teste):
--   admin@biblioteca.com            -> admin123
--   maria.voluntaria@biblioteca.com -> maria123
--   joao.silva@biblioteca.com       -> joao123
-- Para criar novos usuários, gere o hash com a classe util.GerarHashSenha.
-- ---------------------------------------------------------------------
INSERT INTO usuario (nome, email, senha) VALUES
('Administrador', 'admin@biblioteca.com',
 'pbkdf2$120000$cFPxGm9PftMgvpk98SFA0w==$YlyJ0QjkyCuyJr9kv1TvOQNobV63OAryhedizSYiwCs='),
('Maria Oliveira', 'maria.voluntaria@biblioteca.com',
 'pbkdf2$120000$kGE/ClY38N0jOSuPv+GYBw==$2hXhoW73nKgBpxrPBEBr1nrU1pC1sLfwvRXsoX9gTE8='),
('João Silva', 'joao.silva@biblioteca.com',
 'pbkdf2$120000$mQNj5zB0ZsiJeXitg5ElMQ==$TiMR1SCAocuZqELI6bWCcV5PAY1Miz7axzUjdCAh1tg=');

-- ---------------------------------------------------------------------
-- Livros iniciais
-- ---------------------------------------------------------------------
INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES
('Dom Casmurro',                    'Machado de Assis',       'Penguin-Companhia', 1899, '9788582850350', 4),
('Memórias Póstumas de Brás Cubas', 'Machado de Assis',       'Antofágica',        1881, '9786586490015', 2),
('O Cortiço',                       'Aluísio Azevedo',        'Ática',             1890, '9788508133147', 3),
('Vidas Secas',                     'Graciliano Ramos',       'Record',            1938, '9788501115652', 5),
('Grande Sertão: Veredas',          'João Guimarães Rosa',    'Companhia das Letras', 1956, '9788535932515', 1),
('A Hora da Estrela',               'Clarice Lispector',      'Rocco',             1977, '9788532508120', 3),
('Capitães da Areia',               'Jorge Amado',            'Companhia das Letras', 1937, '9788535914061', 6),
('O Alquimista',                    'Paulo Coelho',           'Paralela',          1988, '9788584390670', 2),
('Código Limpo',                    'Robert C. Martin',       'Alta Books',        2008, '9788576082675', 2),
('Padrões de Projeto',              'Erich Gamma et al.',     'Bookman',           1994, '9788573076103', 1);

-- Conferência
SELECT id, nome, email FROM usuario;
SELECT * FROM livro;
SELECT * FROM emprestimo;
