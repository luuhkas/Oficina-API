-- ============================================================
-- V1 — Criacao das 12 tabelas do dominio "Oficina Mecanica".
-- Ordem respeita dependencias de chave estrangeira.
-- ============================================================

-- ============================================================
-- TABELAS BASE (sem FKs)
-- ============================================================

CREATE TABLE enderecos (
    id            BIGSERIAL    PRIMARY KEY,
    logradouro    VARCHAR(150) NOT NULL,
    numero        VARCHAR(20)  NOT NULL,
    complemento   VARCHAR(60),
    bairro        VARCHAR(80)  NOT NULL,
    cidade        VARCHAR(80)  NOT NULL,
    uf            VARCHAR(2)   NOT NULL,
    cep           VARCHAR(9)
);

CREATE TABLE usuarios (
    id            BIGSERIAL    PRIMARY KEY,
    nome          VARCHAR(120) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    senha_hash    VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN','ATENDENTE','MECANICO')),
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE categorias (
    id            BIGSERIAL    PRIMARY KEY,
    nome          VARCHAR(80)  NOT NULL UNIQUE,
    descricao     VARCHAR(255)
);

-- ============================================================
-- TABELAS QUE DEPENDEM DE enderecos
-- ============================================================

CREATE TABLE fornecedores (
    id            BIGSERIAL    PRIMARY KEY,
    razao_social  VARCHAR(150) NOT NULL,
    cnpj          VARCHAR(14)  NOT NULL UNIQUE,
    telefone      VARCHAR(20),
    email         VARCHAR(150),
    endereco_id   BIGINT       REFERENCES enderecos(id) ON DELETE SET NULL
);

CREATE TABLE clientes (
    id            BIGSERIAL    PRIMARY KEY,
    nome          VARCHAR(120) NOT NULL,
    cpf_cnpj      VARCHAR(14)  NOT NULL UNIQUE,
    telefone      VARCHAR(20),
    email         VARCHAR(150),
    endereco_id   BIGINT       REFERENCES enderecos(id) ON DELETE SET NULL,
    criado_em     TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================================
-- TABELAS QUE DEPENDEM DE clientes / categorias / fornecedores
-- ============================================================

CREATE TABLE veiculos (
    id            BIGSERIAL    PRIMARY KEY,
    placa         VARCHAR(8)   NOT NULL UNIQUE,
    marca         VARCHAR(60)  NOT NULL,
    modelo        VARCHAR(80)  NOT NULL,
    ano           INTEGER,
    cor           VARCHAR(30),
    km            INTEGER,
    cliente_id    BIGINT       NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT
);

CREATE TABLE pecas (
    id            BIGSERIAL    PRIMARY KEY,
    nome          VARCHAR(120) NOT NULL,
    codigo        VARCHAR(50)  NOT NULL UNIQUE,
    preco_venda   NUMERIC(15,2) NOT NULL CHECK (preco_venda >= 0),
    estoque       INTEGER      NOT NULL DEFAULT 0 CHECK (estoque >= 0),
    categoria_id  BIGINT       NOT NULL REFERENCES categorias(id) ON DELETE RESTRICT,
    fornecedor_id BIGINT       NOT NULL REFERENCES fornecedores(id) ON DELETE RESTRICT
);

CREATE TABLE servicos (
    id                    BIGSERIAL    PRIMARY KEY,
    nome                  VARCHAR(120) NOT NULL,
    descricao             VARCHAR(500),
    preco_base            NUMERIC(15,2) NOT NULL CHECK (preco_base >= 0),
    duracao_estimada_min  INTEGER,
    categoria_id          BIGINT       NOT NULL REFERENCES categorias(id) ON DELETE RESTRICT
);

CREATE TABLE mecanicos (
    id             BIGSERIAL    PRIMARY KEY,
    nome           VARCHAR(120) NOT NULL,
    cpf            VARCHAR(11)  UNIQUE,
    especialidade  VARCHAR(80),
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    usuario_id     BIGINT       UNIQUE REFERENCES usuarios(id) ON DELETE SET NULL
);

-- ============================================================
-- ORDENS DE SERVICO E ENTIDADES DEPENDENTES
-- ============================================================

CREATE TABLE ordens_servico (
    id                       BIGSERIAL    PRIMARY KEY,
    numero                   VARCHAR(20)  NOT NULL UNIQUE,
    veiculo_id               BIGINT       NOT NULL REFERENCES veiculos(id) ON DELETE RESTRICT,
    cliente_id               BIGINT       NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    mecanico_responsavel_id  BIGINT       REFERENCES mecanicos(id) ON DELETE SET NULL,
    status                   VARCHAR(20)  NOT NULL CHECK (status IN ('ABERTA','EM_ANDAMENTO','CONCLUIDA','CANCELADA')),
    aberta_em                TIMESTAMP    NOT NULL DEFAULT NOW(),
    fechada_em               TIMESTAMP,
    observacao               VARCHAR(1000),
    valor_total              NUMERIC(15,2) NOT NULL DEFAULT 0 CHECK (valor_total >= 0)
);

CREATE TABLE itens_os (
    id                 BIGSERIAL    PRIMARY KEY,
    ordem_servico_id   BIGINT       NOT NULL REFERENCES ordens_servico(id) ON DELETE CASCADE,
    tipo               VARCHAR(10)  NOT NULL CHECK (tipo IN ('PECA','SERVICO')),
    peca_id            BIGINT       REFERENCES pecas(id) ON DELETE RESTRICT,
    servico_id         BIGINT       REFERENCES servicos(id) ON DELETE RESTRICT,
    quantidade         INTEGER      NOT NULL CHECK (quantidade > 0),
    valor_unitario     NUMERIC(15,2) NOT NULL CHECK (valor_unitario >= 0),
    valor_total        NUMERIC(15,2) NOT NULL CHECK (valor_total >= 0),
    CONSTRAINT chk_item_peca_ou_servico CHECK (
        (tipo = 'PECA'    AND peca_id    IS NOT NULL AND servico_id IS NULL) OR
        (tipo = 'SERVICO' AND servico_id IS NOT NULL AND peca_id    IS NULL)
    )
);

CREATE TABLE pagamentos (
    id                 BIGSERIAL    PRIMARY KEY,
    ordem_servico_id   BIGINT       NOT NULL REFERENCES ordens_servico(id) ON DELETE CASCADE,
    forma              VARCHAR(20)  NOT NULL CHECK (forma IN ('DINHEIRO','CARTAO_CREDITO','CARTAO_DEBITO','PIX','BOLETO')),
    valor              NUMERIC(15,2) NOT NULL CHECK (valor > 0),
    pago_em            TIMESTAMP    NOT NULL,
    observacao         VARCHAR(255)
);

-- ============================================================
-- INDICES uteis para buscas frequentes
-- ============================================================

CREATE INDEX idx_clientes_nome      ON clientes (LOWER(nome));
CREATE INDEX idx_veiculos_cliente   ON veiculos (cliente_id);
CREATE INDEX idx_pecas_categoria    ON pecas (categoria_id);
CREATE INDEX idx_pecas_fornecedor   ON pecas (fornecedor_id);
CREATE INDEX idx_servicos_categoria ON servicos (categoria_id);
CREATE INDEX idx_ordens_status      ON ordens_servico (status);
CREATE INDEX idx_ordens_cliente     ON ordens_servico (cliente_id);
CREATE INDEX idx_ordens_veiculo     ON ordens_servico (veiculo_id);
CREATE INDEX idx_ordens_aberta_em   ON ordens_servico (aberta_em);
CREATE INDEX idx_itens_os           ON itens_os (ordem_servico_id);
CREATE INDEX idx_pagamentos_os      ON pagamentos (ordem_servico_id);
