-- T171 (Sprint 5, PBI-33, RF31): vínculos por estudo. O papel de PESQUISADOR e o de PARTICIPANTE passam a valer por
-- estudo (conta + estudo + papel); ADMINISTRADOR e COORDENADOR continuam perfis globais da conta. Uma conta tem no
-- máximo um vínculo por estudo. O preenchimento com os dados existentes é a migration Java V8_33_2 (ajuste 1 das
-- convenções da Sprint 5: o projeto não gera UUID em SQL de migration). SQL portável (H2 e PostgreSQL), sem
-- ON DELETE CASCADE e sem índice parcial.
CREATE TABLE IF NOT EXISTS vinculos_estudo (
    id             UUID         NOT NULL,
    usuario_id     UUID         NOT NULL,
    estudo_id      UUID         NOT NULL,
    papel          VARCHAR(20)  NOT NULL,
    -- Quem criou o vínculo; nulo nos vínculos criados pela migration
    criado_por_id  UUID,
    criado_em      TIMESTAMP    NOT NULL,

    CONSTRAINT pk_vinculos_estudo PRIMARY KEY (id),
    CONSTRAINT fk_vinculos_estudo_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE RESTRICT,
    CONSTRAINT fk_vinculos_estudo_estudo FOREIGN KEY (estudo_id)
        REFERENCES estudos (id) ON DELETE RESTRICT,
    CONSTRAINT fk_vinculos_estudo_criado_por FOREIGN KEY (criado_por_id)
        REFERENCES usuarios (id) ON DELETE RESTRICT,
    CONSTRAINT uk_vinculos_estudo_usuario_estudo UNIQUE (usuario_id, estudo_id),
    CONSTRAINT chk_vinculos_estudo_papel CHECK (papel IN ('PESQUISADOR', 'PARTICIPANTE'))
);

CREATE INDEX IF NOT EXISTS idx_vinculos_estudo_estudo ON vinculos_estudo (estudo_id);

-- Revisão da V6_24_1 (T111): a conta deixa de ser de um único candidato no sistema. A mesma conta pode ter candidato
-- em estudos diferentes, mas no máximo um por estudo. Vários candidatos sem conta (usuario_id nulo) continuam valendo.
-- O índice novo nasce antes de o antigo sair, na mesma migration, para o banco nunca ficar sem unicidade.
CREATE UNIQUE INDEX IF NOT EXISTS uk_candidatos_usuario_estudo ON candidatos (usuario_id, estudo_id);
-- No H2 a FK fk_candidatos_usuario (V4) fica apoiada no índice único da V6_24_1, que só pode sair sem ela: a FK sai,
-- o índice antigo sai e a FK volta igual (RESTRICT), agora apoiada no índice novo, que começa por usuario_id.
ALTER TABLE candidatos DROP CONSTRAINT IF EXISTS fk_candidatos_usuario;
DROP INDEX IF EXISTS uk_candidatos_usuario;
ALTER TABLE candidatos ADD CONSTRAINT fk_candidatos_usuario FOREIGN KEY (usuario_id)
    REFERENCES usuarios (id) ON DELETE RESTRICT;
