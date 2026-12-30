-- =============================================================
-- V2: acesso ao sistema (login)
-- =============================================================
-- Modelo: docs/dicionario-de-dados.md, seção 2.
-- senha_hash guarda o resultado do BCrypt, nunca a senha.
-- NULL: o funcionário ainda não criou a senha (primeiro acesso).

ALTER TABLE funcionario ADD COLUMN senha_hash VARCHAR(100);
