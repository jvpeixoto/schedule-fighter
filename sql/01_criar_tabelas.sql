-- Schedule Fighter - Entrega 2 - Script de criação das tabelas (PostgreSQL)
-- Crie o banco schedule_fighter, conecte nele e execute este script.
-- Pode ser executado de novo: ele apaga e recria as tabelas.

DROP TABLE IF EXISTS pagamento CASCADE;
DROP TABLE IF EXISTS agendamento CASCADE;
DROP TABLE IF EXISTS disponibilidade CASCADE;
DROP TABLE IF EXISTS aula CASCADE;
DROP TABLE IF EXISTS professor_modalidade CASCADE;
DROP TABLE IF EXISTS modalidade CASCADE;
DROP TABLE IF EXISTS professor CASCADE;
DROP TABLE IF EXISTS aluno CASCADE;
DROP TABLE IF EXISTS usuario CASCADE;

CREATE TABLE usuario (
    id_usuario  SERIAL PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    senha       VARCHAR(255) NOT NULL,
    telefone    VARCHAR(20),
    tipo        VARCHAR(15) NOT NULL CHECK (tipo IN ('ALUNO', 'PROFESSOR', 'ADMIN'))
);

CREATE TABLE aluno (
    id_aluno         SERIAL PRIMARY KEY,
    id_usuario       INTEGER NOT NULL UNIQUE REFERENCES usuario (id_usuario),
    data_nascimento  DATE,
    graduacao        VARCHAR(40)
);

CREATE TABLE professor (
    id_professor  SERIAL PRIMARY KEY,
    id_usuario    INTEGER NOT NULL UNIQUE REFERENCES usuario (id_usuario),
    biografia     TEXT,
    graduacao     VARCHAR(40)
);

CREATE TABLE modalidade (
    id_modalidade  SERIAL PRIMARY KEY,
    nome           VARCHAR(50) NOT NULL UNIQUE
);

-- Tabela associativa (N:N entre professor e modalidade), com chave primária composta
CREATE TABLE professor_modalidade (
    id_professor   INTEGER NOT NULL REFERENCES professor (id_professor),
    id_modalidade  INTEGER NOT NULL REFERENCES modalidade (id_modalidade),
    PRIMARY KEY (id_professor, id_modalidade)
);

CREATE TABLE aula (
    id_aula          SERIAL PRIMARY KEY,
    id_professor     INTEGER NOT NULL REFERENCES professor (id_professor),
    id_modalidade    INTEGER NOT NULL REFERENCES modalidade (id_modalidade),
    titulo           VARCHAR(100) NOT NULL,
    descricao        TEXT,
    duracao_minutos  INTEGER NOT NULL CHECK (duracao_minutos > 0),
    valor            NUMERIC(10,2) NOT NULL CHECK (valor >= 0),
    max_alunos       INTEGER NOT NULL CHECK (max_alunos > 0),
    ativa            BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE disponibilidade (
    id_disponibilidade  SERIAL PRIMARY KEY,
    id_aula             INTEGER NOT NULL REFERENCES aula (id_aula),
    data                DATE NOT NULL,
    hora_inicio         TIME NOT NULL,
    hora_fim            TIME NOT NULL,
    CHECK (hora_fim > hora_inicio)
);

CREATE TABLE agendamento (
    id_agendamento      SERIAL PRIMARY KEY,
    id_aluno            INTEGER NOT NULL REFERENCES aluno (id_aluno),
    id_disponibilidade  INTEGER NOT NULL REFERENCES disponibilidade (id_disponibilidade),
    status              VARCHAR(15) NOT NULL DEFAULT 'PENDENTE'
                        CHECK (status IN ('PENDENTE', 'CONFIRMADO', 'CANCELADO')),
    data_reserva        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (id_aluno, id_disponibilidade)   -- RN02: aluno não agenda o mesmo horário duas vezes
);

CREATE TABLE pagamento (
    id_pagamento     SERIAL PRIMARY KEY,
    id_agendamento   INTEGER NOT NULL UNIQUE REFERENCES agendamento (id_agendamento),
    valor            NUMERIC(10,2) NOT NULL CHECK (valor >= 0),
    data_vencimento  DATE NOT NULL,
    data_pagamento   DATE,
    forma_pagamento  VARCHAR(20) CHECK (forma_pagamento IN ('PIX', 'CARTAO', 'DINHEIRO')),
    status           VARCHAR(15) NOT NULL DEFAULT 'PENDENTE'
                     CHECK (status IN ('PENDENTE', 'PAGO', 'CANCELADO'))
);
