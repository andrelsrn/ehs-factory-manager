-- V9__seed_catalogo_nr.sql
-- Popula o catálogo de treinamentos / NRs (com proteção contra duplicação)

INSERT INTO training_catalog (id, name, nr_code, validity_months, workload_hours, active, created_at)
VALUES
    -- Integração e Segurança Geral
    (gen_random_uuid(), 'Integração de Segurança e Saúde no Trabalho', 'NR-01', 12, 4, TRUE, NOW()),
    (gen_random_uuid(), 'CIPA - Comissão Interna de Prevenção de Acidentes e Assédio', 'NR-05', 12, 20, TRUE, NOW()),
    (gen_random_uuid(), 'Uso, Guarda e Conservação de EPI', 'NR-06', 12, 2, TRUE, NOW()),

    -- Riscos Críticos e Máquinas
    (gen_random_uuid(), 'Segurança em Instalações e Serviços em Eletricidade (Básico)', 'NR-10', 24, 40, TRUE, NOW()),
    (gen_random_uuid(), 'Segurança em Eletricidade (Reciclagem)', 'NR-10', 24, 8, TRUE, NOW()),
    (gen_random_uuid(), 'Operação de Empilhadeira e Transporte de Materiais', 'NR-11', 12, 16, TRUE, NOW()),
    (gen_random_uuid(), 'Operação de Ponte Rolante e Talhas', 'NR-11', 12, 16, TRUE, NOW()),
    (gen_random_uuid(), 'Segurança no Trabalho em Máquinas e Equipamentos', 'NR-12', 24, 8, TRUE, NOW()),
    (gen_random_uuid(), 'Operação de Caldeiras', 'NR-13', 12, 40, TRUE, NOW()),
    (gen_random_uuid(), 'Operação de Vasos de Pressão', 'NR-13', 12, 40, TRUE, NOW()),

    -- Ergonomia, Saúde e Ambiente
    (gen_random_uuid(), 'Ergonomia e Levantamento Manual de Cargas', 'NR-17', 24, 4, TRUE, NOW()),
    (gen_random_uuid(), 'Manuseio de Produtos Químicos e FISPQ (GHS)', 'NR-20', 12, 8, TRUE, NOW()),
    (gen_random_uuid(), 'Brigada de Incêndio e Primeiros Socorros', 'NR-23', 12, 8, TRUE, NOW()),

    -- Espaço Confinado e Altura
    (gen_random_uuid(), 'Trabalho em Espaço Confinado (Trabalhador e Vigia)', 'NR-33', 12, 16, TRUE, NOW()),
    (gen_random_uuid(), 'Trabalho em Espaço Confinado (Supervisor de Entrada)', 'NR-33', 12, 40, TRUE, NOW()),
    (gen_random_uuid(), 'Trabalho em Altura', 'NR-35', 24, 8, TRUE, NOW())
    ON CONFLICT DO NOTHING;