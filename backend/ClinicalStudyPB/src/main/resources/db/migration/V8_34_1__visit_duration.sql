-- T178 (Sprint 5, RF23): duração em minutos nas visitas planejadas e agendadas.
-- O DEFAULT 60 preenche os registros existentes e preserva os INSERTs dos scripts de demonstração.
-- O limite de 1440 minutos é compartilhado com a regra de domínio DuracaoDeVisita.
ALTER TABLE visitas_planejadas ADD COLUMN IF NOT EXISTS duracao_minutos INTEGER NOT NULL DEFAULT 60;
ALTER TABLE visitas_agendadas ADD COLUMN IF NOT EXISTS duracao_minutos INTEGER NOT NULL DEFAULT 60;

ALTER TABLE visitas_planejadas ADD CONSTRAINT chk_visitas_duracao
    CHECK (duracao_minutos BETWEEN 1 AND 1440);

ALTER TABLE visitas_agendadas ADD CONSTRAINT chk_visitas_agendadas_duracao
    CHECK (duracao_minutos BETWEEN 1 AND 1440);
