-- Ajusta os proximos identificadores automaticos
-- apos a insercao dos dados iniciais da V2.

ALTER TABLE plano_de_voo
    ALTER COLUMN id RESTART WITH 6;

ALTER TABLE piloto
    ALTER COLUMN id RESTART WITH 7;