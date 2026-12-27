CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       full_name VARCHAR(150) NOT NULL,
                       email VARCHAR(150) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(30) NOT NULL CHECK (role IN ('SEGURANCA', 'SAUDE', 'SUPERVISOR')),
                       sector_id UUID REFERENCES factory_sectors(id), -- Obrigatório quando role = 'SUPERVISOR'
                       active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);