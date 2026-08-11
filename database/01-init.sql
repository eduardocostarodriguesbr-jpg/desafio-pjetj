CREATE DATABASE IF NOT EXISTS desafio_pjetj
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE desafio_pjetj;


CREATE TABLE tipo_usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    origem CHAR(1) NOT NULL,
    descricao VARCHAR(50) NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uk_tipo_usuario_origem UNIQUE (origem)
);


CREATE TABLE usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    matricula VARCHAR(30),
    data_nascimento DATE,
    email VARCHAR(150) NOT NULL,
    tipo_usuario_id BIGINT NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_usuario_tipo_usuario
        FOREIGN KEY (tipo_usuario_id)
        REFERENCES tipo_usuario(id)
);


INSERT INTO tipo_usuario (origem, descricao) VALUES
('M', 'Magistrado'),
('F', 'Funcionário'),
('T', 'Terceirizado'),
('A', 'Aposentado'),
('P', 'Pensionista'),
('C', 'Cotista'),
('E', 'Externo');