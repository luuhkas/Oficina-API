-- ============================================================
-- V2 — Seed de dados iniciais.
-- Cria categorias base, um endereco/fornecedor exemplo e
-- o usuario administrador (necessario para o login JWT).
-- ============================================================

-- Categorias iniciais
INSERT INTO categorias (nome, descricao) VALUES
    ('Motor',       'Pecas e servicos relacionados ao motor do veiculo'),
    ('Suspensao',   'Componentes do sistema de suspensao'),
    ('Freios',      'Pastilhas, discos, fluidos e demais itens de frenagem'),
    ('Eletrica',    'Bateria, alternador, fiacao e sistema eletrico em geral'),
    ('Pneus',       'Pneus, balanceamento e alinhamento');

-- Endereco do fornecedor exemplo (Curitiba/PR)
INSERT INTO enderecos (logradouro, numero, complemento, bairro, cidade, uf, cep)
VALUES ('Rua Sete de Setembro', '1234', 'Sala 5', 'Centro', 'Curitiba', 'PR', '80060000');

-- Fornecedor exemplo, vinculado ao endereco recem-criado
INSERT INTO fornecedores (razao_social, cnpj, telefone, email, endereco_id)
VALUES (
    'Auto Pecas Brasil LTDA',
    '12345678000190',
    '4133221100',
    'contato@autopecasbrasil.com.br',
    (SELECT id FROM enderecos WHERE logradouro = 'Rua Sete de Setembro' AND numero = '1234')
);

-- Usuario administrador inicial
-- Senha em texto puro: admin123
-- Hash BCrypt (10 rounds) gerado durante a Fase 2 do projeto
INSERT INTO usuarios (nome, email, senha_hash, role, ativo)
VALUES (
    'Administrador',
    'admin@oficina.com',
    '$2a$10$ACsa5ouL/g38ZEDAFJvp8eK.zI64d/NnZT8b9zsBWQ0nKm3LP5J/u',
    'ADMIN',
    TRUE
);
