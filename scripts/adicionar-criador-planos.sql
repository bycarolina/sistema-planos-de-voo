BEGIN;

ALTER TABLE planos_voo
    ADD COLUMN IF NOT EXISTS criador VARCHAR(100);

UPDATE planos_voo
SET criador = 'operador1'
WHERE criador IS NULL;

ALTER TABLE planos_voo
    ALTER COLUMN criador SET NOT NULL;

COMMIT;
