-- Script de referencia do banco "biblioteca".
-- Com JPA/Hibernate (hibernate.hbm2ddl.auto=update) as tabelas sao criadas
-- automaticamente a partir das entidades. O DAO JDBC cria apenas a tabela
-- "livro" (ver factory.FactoryConnection#inicializarSchemaJDBC).

CREATE DATABASE IF NOT EXISTS biblioteca;
USE biblioteca;

CREATE TABLE IF NOT EXISTS livro (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    titulo                VARCHAR(150) NOT NULL,
    autor                 VARCHAR(100) NOT NULL,
    isbn                  VARCHAR(20)  NULL UNIQUE,
    editora               VARCHAR(100) NULL,
    ano_publicacao        INT          NULL,
    quantidade_total      INT          NOT NULL,
    quantidade_disponivel INT          NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS usuario (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    nome     VARCHAR(100) NOT NULL,
    email    VARCHAR(120) NOT NULL UNIQUE,
    telefone VARCHAR(20)  NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS emprestimo (
    id                      BIGINT      NOT NULL AUTO_INCREMENT,
    livro_id                BIGINT      NOT NULL,
    usuario_id              BIGINT      NOT NULL,
    data_emprestimo         DATE        NOT NULL,
    data_prevista_devolucao DATE        NOT NULL,
    data_devolucao          DATE        NULL,
    situacao                VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_emprestimo_livro   FOREIGN KEY (livro_id)   REFERENCES livro (id),
    CONSTRAINT fk_emprestimo_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);
