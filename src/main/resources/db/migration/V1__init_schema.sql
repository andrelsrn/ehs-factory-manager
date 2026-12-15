-- 1. Estrutura Fabril e Colaboradores (HR)
CREATE TABLE factory_sectors (
                                 id UUID PRIMARY KEY,
                                 name VARCHAR(100) NOT NULL,
                                 risk_grade INT NOT NULL CHECK (risk_grade BETWEEN 1 AND 4),
                                 active BOOLEAN NOT NULL DEFAULT TRUE,
                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP
);

CREATE TABLE employees (
                           id UUID PRIMARY KEY,
                           registration_number VARCHAR(20) UNIQUE NOT NULL,
                           full_name VARCHAR(150) NOT NULL,
                           cpf VARCHAR(11) UNIQUE NOT NULL,
                           hire_date DATE NOT NULL,
                           job_title VARCHAR(100) NOT NULL,
                           shift VARCHAR(30) NOT NULL,
                           sector_id UUID NOT NULL REFERENCES factory_sectors(id),
                           status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP
);

-- 2. Segurança: EPIs (NR-06)
CREATE TABLE ppe_catalog (
                             id UUID PRIMARY KEY,
                             name VARCHAR(120) NOT NULL,
                             ca_number VARCHAR(20) NOT NULL,
                             ca_expiration_date DATE NOT NULL,
                             default_lifespan_days INT NOT NULL,
                             stock_quantity INT NOT NULL DEFAULT 0,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP
);

CREATE TABLE ppe_deliveries (
                                id UUID PRIMARY KEY,
                                employee_id UUID NOT NULL REFERENCES employees(id),
                                ppe_id UUID NOT NULL REFERENCES ppe_catalog(id),
                                quantity INT NOT NULL DEFAULT 1,
                                delivery_date TIMESTAMP NOT NULL,
                                expected_replacement_date DATE NOT NULL,
                                digital_signature_hash VARCHAR(64) NOT NULL,
                                delivery_reason VARCHAR(50) NOT NULL,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Segurança: Acidentes e Análise Holística
CREATE TABLE body_parts (
                            id UUID PRIMARY KEY,
                            esocial_code VARCHAR(15) UNIQUE NOT NULL,
                            name VARCHAR(100) NOT NULL,
                            anatomical_group VARCHAR(50) NOT NULL
);

CREATE TABLE incidents (
                           id UUID PRIMARY KEY,
                           protocol_number VARCHAR(30) UNIQUE NOT NULL,
                           employee_id UUID NOT NULL REFERENCES employees(id),
                           occurrence_sector_id UUID NOT NULL REFERENCES factory_sectors(id),
                           occurrence_datetime TIMESTAMP NOT NULL,
                           tenure_days_at_incident INT NOT NULL,
                           incident_type VARCHAR(30) NOT NULL,
                           severity VARCHAR(30) NOT NULL,
                           body_part_id UUID REFERENCES body_parts(id),
                           cat_number VARCHAR(30),
                           description TEXT NOT NULL,
                           holistic_analysis JSONB,
                           status VARCHAR(30) NOT NULL DEFAULT 'UNDER_INVESTIGATION',
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP
);

-- 4. Segurança: Kaizens e Ergonomia
CREATE TABLE safety_kaizens (
                                id UUID PRIMARY KEY,
                                title VARCHAR(150) NOT NULL,
                                author_id UUID NOT NULL REFERENCES employees(id),
                                sector_id UUID NOT NULL REFERENCES factory_sectors(id),
                                category VARCHAR(30) NOT NULL,
                                ergonomic_score_before INT,
                                ergonomic_score_after INT,
                                before_image_url TEXT,
                                after_image_url TEXT,
                                problem_description TEXT NOT NULL,
                                solution_implemented TEXT NOT NULL,
                                status VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW',
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMP
);

-- 5. Saúde Ocupacional e Sigilo Médico
CREATE TABLE medical_staff (
                               id UUID PRIMARY KEY,
                               full_name VARCHAR(150) NOT NULL,
                               license_number VARCHAR(30) UNIQUE NOT NULL,
                               specialty VARCHAR(50) NOT NULL,
                               active BOOLEAN NOT NULL DEFAULT TRUE,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE medical_appointments (
                                      id UUID PRIMARY KEY,
                                      employee_id UUID NOT NULL REFERENCES employees(id),
                                      doctor_id UUID NOT NULL REFERENCES medical_staff(id),
                                      appointment_type VARCHAR(30) NOT NULL,
                                      scheduled_at TIMESTAMP NOT NULL,
                                      aso_result VARCHAR(20),
                                      clinical_notes_encrypted BYTEA,
                                      status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      updated_at TIMESTAMP
);

CREATE TABLE sick_leaves (
                             id UUID PRIMARY KEY,
                             employee_id UUID NOT NULL REFERENCES employees(id),
                             incident_id UUID REFERENCES incidents(id),
                             start_date DATE NOT NULL,
                             end_date DATE NOT NULL,
                             total_days INT NOT NULL,
                             icd10_code VARCHAR(10),
                             inss_referral BOOLEAN GENERATED ALWAYS AS (total_days > 15) STORED,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índices para acelerar o Dashboard
CREATE INDEX idx_incidents_sector ON incidents(occurrence_sector_id);
CREATE INDEX idx_incidents_body_part ON incidents(body_part_id);
CREATE INDEX idx_incidents_tenure ON incidents(tenure_days_at_incident);
CREATE INDEX idx_ppe_deliveries_replacement ON ppe_deliveries(expected_replacement_date);