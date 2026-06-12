-- ============================================================
-- V0 — Migration inicial (placeholder da Fase 1).
-- Cria tabela de metadados da aplicacao.
-- As tabelas do dominio (clientes, veiculos, OS, ...) serao
-- criadas na V1 (Fase 2 do roadmap).
-- ============================================================

CREATE TABLE app_info (
    id            SERIAL PRIMARY KEY,
    versao        VARCHAR(20)  NOT NULL,
    inicializado_em TIMESTAMP  NOT NULL DEFAULT NOW()
);

INSERT INTO app_info (versao) VALUES ('0.0.1-fase1');
