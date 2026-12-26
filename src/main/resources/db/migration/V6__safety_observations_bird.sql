CREATE TABLE safety_observations (
                                     id UUID PRIMARY KEY,
                                     protocol_number VARCHAR(30) UNIQUE NOT NULL,

    -- Quem reportou
                                     reporter_name VARCHAR(150) NOT NULL,
                                     reporter_matricula VARCHAR(30) NOT NULL,
                                     work_sector_id UUID NOT NULL REFERENCES factory_sectors(id),

    -- Onde viu a condição/comportamento
                                     occurrence_sector_id UUID NOT NULL REFERENCES factory_sectors(id),

    -- Tipo e item escolhido da lista padronizada
                                     observation_type VARCHAR(30) NOT NULL, -- UNSAFE_CONDITION | UNSAFE_ACT
                                     selected_item VARCHAR(150) NOT NULL,
                                     details TEXT,

    -- Tratativa interna (Pirâmide de Bird)
                                     status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN | IN_ACTION | RESOLVED | DISMISSED
                                     action_taken TEXT,
                                     created_at TIMESTAMP NOT NULL DEFAULT NOW(),
                                     resolved_at TIMESTAMP
);

CREATE INDEX idx_obs_occurrence_sector ON safety_observations(occurrence_sector_id);
CREATE INDEX idx_obs_type ON safety_observations(observation_type);
CREATE INDEX idx_obs_status ON safety_observations(status);
CREATE INDEX idx_obs_created ON safety_observations(created_at);