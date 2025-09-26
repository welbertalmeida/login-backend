CREATE DATABASE db_midas;

CREATE TABLE usuarios (
    id VARCHAR PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    nome VARCHAR(100),
    email VARCHAR(100) UNIQUE
);

CREATE TABLE carteiras (
    id VARCHAR PRIMARY KEY,
    nomeConta VARCHAR(100) NOT NULL,
    saldo NUMERIC(15,2) DEFAULT 0,
    descricaoConta TEXT,
    meta NUMERIC(15,2),
    tipo VARCHAR(50),
    detalhes TEXT,
    id_icone VARCHAR(10),
    id_cor VARCHAR(10)
);

CREATE TABLE categorias (
    id VARCHAR PRIMARY KEY,
    nome VARCHAR(100) NOT NULL
);

CREATE TABLE tutoriais (
    id SERIAL PRIMARY KEY,
    url TEXT,
    titulo VARCHAR(200),
    descricao TEXT,
    youtubeId VARCHAR(50),
    duracao INT
);

CREATE TABLE lancamentos (
    id SERIAL PRIMARY KEY,
    descricao TEXT NOT NULL,
    valor NUMERIC(15,2) NOT NULL,
    categoria VARCHAR(100),
    id_carteira VARCHAR,
    recorrente BOOLEAN,
    status BOOLEAN,
    tipo VARCHAR(20) CHECK (tipo IN ('receita','despesa')),
    data DATE,
    FOREIGN KEY (id_carteira) REFERENCES carteiras(id)
);

CREATE TABLE objetivos (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    valor NUMERIC(15,2),
    valorInicial NUMERIC(15,2),
    data DATE,
    cor VARCHAR(10),
    descricao TEXT,
    icone VARCHAR(100)
);

CREATE TABLE depositos (
    id BIGINT PRIMARY KEY,
    valor NUMERIC(15,2) NOT NULL,
    data DATE,
    id_objetivo INT REFERENCES objetivos(id)
);

CREATE TABLE tipos_de_objetivos (
    id VARCHAR PRIMARY KEY,
    nome VARCHAR(100) NOT NULL
);

CREATE TABLE lembretes (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT,
    valor NUMERIC(15,2),
    data DATE,
    status BOOLEAN,
    frequencia VARCHAR(50)
);

ALTER TABLE carteiras
  ADD COLUMN id_usuario VARCHAR NOT NULL;

ALTER TABLE carteiras
  ADD CONSTRAINT fk_carteiras_usuario
  FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE objetivos
  ADD COLUMN id_usuario VARCHAR NOT NULL;

ALTER TABLE objetivos
  ADD CONSTRAINT fk_objetivos_usuario
  FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE lembretes
  ADD COLUMN id_usuario VARCHAR NOT NULL;

ALTER TABLE lembretes
  ADD CONSTRAINT fk_lembretes_usuario
  FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE lancamentos
  ADD COLUMN categoria_id VARCHAR;

ALTER TABLE lancamentos
  ADD CONSTRAINT fk_lancamentos_categoria
  FOREIGN KEY (categoria_id) REFERENCES categorias(id)
  ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE objetivos
  ADD COLUMN tipo_id VARCHAR;

ALTER TABLE objetivos
  ADD CONSTRAINT fk_objetivos_tipo
  FOREIGN KEY (tipo_id) REFERENCES tipos_de_objetivos(id)
  ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE lancamentos DROP CONSTRAINT IF EXISTS lancamentos_id_carteira_fkey;
ALTER TABLE lancamentos
  ALTER COLUMN id_carteira SET NOT NULL;

ALTER TABLE lancamentos
  ADD CONSTRAINT fk_lancamentos_carteiras
  FOREIGN KEY (id_carteira) REFERENCES carteiras(id)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE depositos DROP CONSTRAINT IF EXISTS depositos_id_objetivo_fkey;
ALTER TABLE depositos
  ADD CONSTRAINT fk_depositos_objetivos
  FOREIGN KEY (id_objetivo) REFERENCES objetivos(id)
  ON UPDATE CASCADE ON DELETE CASCADE;
