-- T173 (Sprint 5, PBI-33, RF31) - Vinculos por estudo dos dados de demonstracao. Somente dados ficticios. Perfil demo.
-- A V8_33_2 preenche os vinculos do que existe no banco quando ela roda; no perfil demo, porem, os estudos e as contas
-- dos scripts R__ das Sprints 1 a 4 sao criados DEPOIS das migrations versionadas, e ficariam sem vinculo (o
-- pesquisador receberia 404 nos estudos de demonstracao). Este script aplica a eles a mesma regra da V8_33_2
-- (ajuste 3 das convencoes): cada conta pesquisadora ativa com vinculo PESQUISADOR em cada estudo de demonstracao
-- existente, e a conta de cada participante incluido com vinculo PARTICIPANTE no estudo dele.
-- Ids no padrao d8500000-0000-4000-8000-0000000033NN (secao 8 das convencoes). Idempotente: so insere o par
-- (conta, estudo) que ainda nao tem vinculo, entao nao duplica o que a V8_33_2 ou a API ja criaram.
-- A T177 acrescenta a este script os estudos "Demo - Papeis por estudo A/B" (3301, 3302) e a conta de dois papeis.
-- Roda depois dos R__demo_2x (ordem alfabetica da descricao).
-- 1. Participantes (antes dos pesquisadores: no conflito, fica o PARTICIPANTE, como na V8_33_2)
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003311' AS UUID), u.id, e.id, 'PARTICIPANTE', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000001901' AS UUID)
WHERE u.email = 'participante@clinicalstudy.test'
  AND EXISTS (SELECT 1 FROM candidatos c JOIN participacoes p ON p.candidato_id = c.id
              WHERE c.usuario_id = u.id AND c.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003311' AS UUID));
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003312' AS UUID), u.id, e.id, 'PARTICIPANTE', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000001901' AS UUID)
WHERE u.email = 'demo.participante@clinicalstudy.test'
  AND EXISTS (SELECT 1 FROM candidatos c JOIN participacoes p ON p.candidato_id = c.id
              WHERE c.usuario_id = u.id AND c.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003312' AS UUID));
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003313' AS UUID), u.id, e.id, 'PARTICIPANTE', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d7300000-0000-4000-8000-000000002601' AS UUID)
WHERE u.email = 'demo.solicitante@clinicalstudy.test'
  AND EXISTS (SELECT 1 FROM candidatos c JOIN participacoes p ON p.candidato_id = c.id
              WHERE c.usuario_id = u.id AND c.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003313' AS UUID));

-- 2. Pesquisadores ativos em cada estudo de demonstracao das Sprints 1 a 4
-- pesquisador@clinicalstudy.test em seed V2
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003314' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa' AS UUID)
WHERE u.email = 'pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003314' AS UUID));
-- demo.pesquisador@clinicalstudy.test em seed V2
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003315' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa' AS UUID)
WHERE u.email = 'demo.pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003315' AS UUID));
-- pesquisador@clinicalstudy.test em seed V2
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003316' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb' AS UUID)
WHERE u.email = 'pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003316' AS UUID));
-- demo.pesquisador@clinicalstudy.test em seed V2
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003317' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb' AS UUID)
WHERE u.email = 'demo.pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003317' AS UUID));
-- pesquisador@clinicalstudy.test em Demo - Protocolo em planejamento
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003318' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000000101' AS UUID)
WHERE u.email = 'pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003318' AS UUID));
-- demo.pesquisador@clinicalstudy.test em Demo - Protocolo em planejamento
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003319' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000000101' AS UUID)
WHERE u.email = 'demo.pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003319' AS UUID));
-- pesquisador@clinicalstudy.test em Demo - Recrutamento com ultima vaga
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003320' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000000102' AS UUID)
WHERE u.email = 'pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003320' AS UUID));
-- demo.pesquisador@clinicalstudy.test em Demo - Recrutamento com ultima vaga
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003321' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000000102' AS UUID)
WHERE u.email = 'demo.pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003321' AS UUID));
-- pesquisador@clinicalstudy.test em Demo - Acompanhamento de participantes
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003322' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000001901' AS UUID)
WHERE u.email = 'pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003322' AS UUID));
-- demo.pesquisador@clinicalstudy.test em Demo - Acompanhamento de participantes
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003323' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d6300000-0000-4000-8000-000000001901' AS UUID)
WHERE u.email = 'demo.pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003323' AS UUID));
-- pesquisador@clinicalstudy.test em Demo - Solicitacoes do participante
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003324' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d7300000-0000-4000-8000-000000002601' AS UUID)
WHERE u.email = 'pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003324' AS UUID));
-- demo.pesquisador@clinicalstudy.test em Demo - Solicitacoes do participante
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003325' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d7300000-0000-4000-8000-000000002601' AS UUID)
WHERE u.email = 'demo.pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003325' AS UUID));
-- pesquisador@clinicalstudy.test em Demo - Estudo encerrado
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003326' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d7300000-0000-4000-8000-000000002901' AS UUID)
WHERE u.email = 'pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003326' AS UUID));
-- demo.pesquisador@clinicalstudy.test em Demo - Estudo encerrado
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003327' AS UUID), u.id, e.id, 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
FROM usuarios u JOIN estudos e ON e.id = CAST('d7300000-0000-4000-8000-000000002901' AS UUID)
WHERE u.email = 'demo.pesquisador@clinicalstudy.test'
  AND u.perfil = 'PESQUISADOR' AND u.ativo = TRUE
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id AND v.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.id = CAST('d8500000-0000-4000-8000-000000003327' AS UUID));
