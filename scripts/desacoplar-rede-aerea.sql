BEGIN;

DO $$
DECLARE
    fk RECORD;
BEGIN
    FOR fk IN
        SELECT conrelid::regclass AS tabela, conname
        FROM pg_constraint
        WHERE contype = 'f'
          AND (
              (conrelid = 'planos_voo'::regclass
               AND confrelid = 'aeroportos'::regclass)
              OR
              (conrelid = 'trechos_plano_voo'::regclass
               AND confrelid = 'aerovias'::regclass)
          )
    LOOP
        EXECUTE format(
            'ALTER TABLE %s DROP CONSTRAINT %I',
            fk.tabela, fk.conname
        );
    END LOOP;
END $$;

COMMIT;
