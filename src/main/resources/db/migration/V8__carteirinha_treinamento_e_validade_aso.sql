-- 1. Adiciona data de vencimento do ASO na tabela de consultas médicas
ALTER TABLE medical_appointments
    ADD COLUMN IF NOT EXISTS expiration_date DATE;

CREATE INDEX IF NOT EXISTS idx_appointments_expiration
    ON medical_appointments(expiration_date);

-- 2. Catálogo de treinamentos / NRs (NR-10, NR-12, NR-35, Empilhadeira, etc.)
CREATE TABLE IF NOT EXISTS training_catalog (
                                                id UUID PRIMARY KEY,
                                                name VARCHAR(150) NOT NULL,
    nr_code VARCHAR(20) NOT NULL,
    validity_months INT NOT NULL,
    workload_hours INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
    );

-- 3. Treinamentos realizados por cada colaborador (base da Carteirinha Digital)
CREATE TABLE IF NOT EXISTS employee_trainings (
                                                  id UUID PRIMARY KEY,
                                                  employee_id UUID NOT NULL REFERENCES employees(id),
    training_id UUID NOT NULL REFERENCES training_catalog(id),
    completion_date DATE NOT NULL,
    expiration_date DATE NOT NULL,
    instructor_name VARCHAR(150),
    certificate_url TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'VALID',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
    );

CREATE INDEX IF NOT EXISTS idx_emp_trainings_employee
    ON employee_trainings(employee_id);
CREATE INDEX IF NOT EXISTS idx_emp_trainings_expiration
    ON employee_trainings(expiration_date);

-- 4. Log anti-spam para os alertas de e-mail
CREATE TABLE IF NOT EXISTS notification_logs (
                                                 id UUID PRIMARY KEY,
                                                 reference_type VARCHAR(30) NOT NULL,
    reference_id UUID NOT NULL,
    recipient_email VARCHAR(150) NOT NULL,
    alert_stage VARCHAR(30) NOT NULL,
    sent_at TIMESTAMP NOT NULL DEFAULT NOW()
    );

CREATE INDEX IF NOT EXISTS idx_notif_ref_stage
    ON notification_logs(reference_type, reference_id, alert_stage);