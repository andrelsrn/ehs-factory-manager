-- Sequence para gerar matrícula automática (começando em 1001 para não colidir com testes antigos)
CREATE SEQUENCE IF NOT EXISTS seq_employee_matricula START WITH 1001 INCREMENT BY 1;

-- Novos setores industriais (ajusta o nome das colunas se sua tabela factory_sectors tiver alguma constraint única diferente)
INSERT INTO factory_sectors (id, name, risk_grade, active)
VALUES
    (gen_random_uuid(), 'Body Shop',      4, TRUE),
    (gen_random_uuid(), 'Trim & Chassis', 3, TRUE),
    (gen_random_uuid(), 'Paint',          4, TRUE),
    (gen_random_uuid(), 'Plastic',        3, TRUE),
    (gen_random_uuid(), 'Usinagem',       4, TRUE),
    (gen_random_uuid(), 'Logística',      2, TRUE),
    (gen_random_uuid(), 'Qualidade',      1, TRUE),
    (gen_random_uuid(), 'Manutenção',     4, TRUE),
    (gen_random_uuid(), 'Utilidades',     3, TRUE),
    (gen_random_uuid(), 'Administrativo', 1, TRUE)
    ON CONFLICT DO NOTHING;