CREATE TABLE Usuario (
    id_usuario BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    tipo VARCHAR(25) NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    CONSTRAINT chk_usuario_tipo CHECK (tipo IN ('ORGANIZADOR', 'PARTICIPANTE'))
);

CREATE TABLE Evento (
    id_evento BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT,
    status VARCHAR(25) NOT NULL DEFAULT 'PLANEJADO',
    data_inicio TIMESTAMP NOT NULL,
    data_fim TIMESTAMP NOT NULL,
    limite_vagas INT NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_organizador BIGINT NOT NULL,
    CONSTRAINT fk_evento_organizador FOREIGN KEY(id_organizador) REFERENCES Usuario(id_usuario),
    CONSTRAINT chk_evento_status CHECK (status IN ('PLANEJADO', 'ABERTO', 'CANCELADO', 'FINALIZADO'))
);

CREATE TABLE Inscricao (
    id_usuario BIGINT NOT NULL,
    id_evento BIGINT NOT NULL,
    data_inscricao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_inscricao PRIMARY KEY(id_usuario, id_evento),
    CONSTRAINT fk_inscricao_usuario FOREIGN KEY(id_usuario) REFERENCES Usuario(id_usuario),
    CONSTRAINT fk_inscricao_evento FOREIGN KEY(id_evento) REFERENCES Evento(id_evento)
);