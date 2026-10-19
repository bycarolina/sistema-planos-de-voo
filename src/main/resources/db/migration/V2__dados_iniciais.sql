
-- Aeroportos obrigatorios

INSERT INTO aeroporto (codigo, nome, quantidade_vagas) VALUES
('POA', 'Porto Alegre', 41),
('FLN', 'Florianopolis', 16),
('CWB', 'Curitiba', 26),
('GRU', 'Guarulhos', 115);

-- Aerovias direcionais obrigatorias

INSERT INTO aerovia
    (identificador, origem_codigo, destino_codigo, distancia)
VALUES
('R1', 'POA', 'FLN', 363),
('R2', 'POA', 'GRU', 865),
('R3', 'GRU', 'POA', 865),
('R4', 'FLN', 'CWB', 245),
('R5', 'CWB', 'FLN', 245),
('R6', 'CWB', 'GRU', 360),
('R7', 'GRU', 'CWB', 360),
('R8', 'FLN', 'POA', 363);

-- Pilotos de demonstracao

INSERT INTO piloto (id, nome) VALUES
(1, 'Ana Martins'),
(2, 'Bruno Almeida'),
(3, 'Carla Ribeiro'),
(4, 'Daniel Costa'),
(5, 'Eduarda Ferreira'),
(6, 'Felipe Souza');

-- Aeronaves de demonstracao

INSERT INTO aeronave (
    prefixo, tipo, velocidade_cruzeiro, autonomia,
    empresa_manutencao, companhia_aerea,
    capacidade_passageiros, capacidade_toneladas
) VALUES
('PR-ABC', 'PARTICULAR', 600, 1800,
 'Oficina Sul', NULL, NULL, NULL),

('PR-DEF', 'PARTICULAR', 650, 2000,
 'Manutencao Aero', NULL, NULL, NULL),

('PT-GHI', 'PASSAGEIROS', 800, 3000,
 NULL, 'Companhia Brasileira', 180, NULL),

('PT-JKL', 'PASSAGEIROS', 750, 2800,
 NULL, 'Linhas Aereas Sul', 120, NULL),

('PR-MNO', 'CARGA', 700, 2500,
 NULL, 'Carga Expressa', NULL, 18),

('PR-PQR', 'CARGA', 650, 2200,
 NULL, 'Logistica Aerea', NULL, 12);

-- Data de referencia: 2026-11-20
-- Cinco planos aprovados, ocupando cinco aerovias distintas.

INSERT INTO plano_de_voo (
    id, piloto_id, aeronave_prefixo,
    origem_codigo, destino_codigo,
    data_hora_partida, situacao
) VALUES
(1, 1, 'PR-ABC', 'POA', 'FLN',
 TIMESTAMP '2026-11-20 08:00:00', 'APROVADO'),

(2, 2, 'PT-GHI', 'POA', 'GRU',
 TIMESTAMP '2026-11-20 09:00:00', 'APROVADO'),

(3, 3, 'PR-DEF', 'FLN', 'CWB',
 TIMESTAMP '2026-11-20 10:00:00', 'APROVADO'),

(4, 4, 'PT-JKL', 'CWB', 'GRU',
 TIMESTAMP '2026-11-20 11:00:00', 'APROVADO'),

(5, 5, 'PR-ABC', 'GRU', 'CWB',
 TIMESTAMP '2026-11-20 13:00:00', 'APROVADO');

-- Trechos dos planos aprovados

INSERT INTO trecho (
    plano_id, ordem, aerovia_identificador,
    altitude, horario_entrada, tipo_passagem,
    vaga_pretendida, tempo_permanencia
) VALUES
(1, 1, 'R1', 26000,
 TIMESTAMP '2026-11-20 08:00:00', 'POUSO', 1, 60),

(2, 1, 'R2', 30000,
 TIMESTAMP '2026-11-20 09:00:00', 'POUSO', 1, 60),

(3, 1, 'R4', 27000,
 TIMESTAMP '2026-11-20 10:00:00', 'POUSO', 2, 60),

(4, 1, 'R6', 30000,
 TIMESTAMP '2026-11-20 11:00:00', 'POUSO', 2, 60),

(5, 1, 'R7', 25000,
 TIMESTAMP '2026-11-20 13:00:00', 'POUSO', 3, 60);

-- Reservas de aerovias por hora ocupada

INSERT INTO reserva_aerovia (
    plano_id, aerovia_identificador, altitude, inicio_slot
) VALUES
(1, 'R1', 26000, TIMESTAMP '2026-11-20 08:00:00'),
(2, 'R2', 30000, TIMESTAMP '2026-11-20 09:00:00'),
(2, 'R2', 30000, TIMESTAMP '2026-11-20 10:00:00'),
(3, 'R4', 27000, TIMESTAMP '2026-11-20 10:00:00'),
(4, 'R6', 30000, TIMESTAMP '2026-11-20 11:00:00'),
(5, 'R7', 25000, TIMESTAMP '2026-11-20 13:00:00');

-- Reservas de vagas por hora ocupada
-- Os horarios consideram chegada calculada e permanencia de 60 minutos.

INSERT INTO reserva_vaga (
    plano_id, aeroporto_codigo, numero_vaga, inicio_slot
) VALUES
(1, 'FLN', 1, TIMESTAMP '2026-11-20 08:00:00'),
(1, 'FLN', 1, TIMESTAMP '2026-11-20 09:00:00'),

(2, 'GRU', 1, TIMESTAMP '2026-11-20 10:00:00'),
(2, 'GRU', 1, TIMESTAMP '2026-11-20 11:00:00'),

(3, 'CWB', 2, TIMESTAMP '2026-11-20 10:00:00'),
(3, 'CWB', 2, TIMESTAMP '2026-11-20 11:00:00'),

(4, 'GRU', 2, TIMESTAMP '2026-11-20 11:00:00'),
(4, 'GRU', 2, TIMESTAMP '2026-11-20 12:00:00'),

(5, 'CWB', 3, TIMESTAMP '2026-11-20 13:00:00'),
(5, 'CWB', 3, TIMESTAMP '2026-11-20 14:00:00');
