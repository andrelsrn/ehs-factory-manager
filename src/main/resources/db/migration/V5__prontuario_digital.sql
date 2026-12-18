-- 1. Permite candidato sem matrícula antes da aprovação no ASO Admissional
ALTER TABLE employees
    ALTER COLUMN registration_number DROP NOT NULL;

-- 2. Prontuário único por pessoa (candidato ou colaborador)
CREATE TABLE IF NOT EXISTS medical_records (
                                               id UUID PRIMARY KEY,
                                               employee_id UUID NOT NULL UNIQUE REFERENCES employees(id),
    allergies TEXT,
    blood_type VARCHAR(5),
    emergency_contact VARCHAR(150),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
    );

-- 3. Entradas/Fichas por especialidade (append-only: nunca sobrescrever)
CREATE TABLE IF NOT EXISTS medical_record_entries (
                                                      id UUID PRIMARY KEY,
                                                      medical_record_id UUID NOT NULL REFERENCES medical_records(id),
    appointment_id UUID REFERENCES medical_appointments(id),
    professional_id UUID NOT NULL REFERENCES medical_staff(id),
    specialty VARCHAR(50) NOT NULL,
    entry_type VARCHAR(40) NOT NULL,
    structured_data JSONB NOT NULL,
    screening_result VARCHAR(30),
    confidential_notes_encrypted BYTEA,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
    );

CREATE INDEX IF NOT EXISTS idx_record_entries_record ON medical_record_entries(medical_record_id);
CREATE INDEX IF NOT EXISTS idx_record_entries_specialty ON medical_record_entries(specialty);