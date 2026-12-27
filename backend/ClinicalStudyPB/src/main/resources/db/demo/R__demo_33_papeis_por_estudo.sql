-- T173 (Sprint 5, PBI-33, RF31) - Vinculos por estudo dos dados de demonstracao. Somente dados ficticios. Perfil demo.
-- A V8_33_2 preenche os vinculos do que existe no banco quando ela roda; no perfil demo, porem, os estudos e as contas
-- dos scripts R__ das Sprints 1 a 4 sao criados DEPOIS das migrations versionadas, e ficariam sem vinculo (o
-- pesquisador receberia 404 nos estudos de demonstracao). Este script aplica a eles a mesma regra da V8_33_2
-- (ajuste 3 das convencoes): cada conta pesquisadora ativa com vinculo PESQUISADOR em cada estudo de demonstracao
-- existente, e a conta de cada participante incluido com vinculo PARTICIPANTE no estudo dele.
-- Ids no padrao d8500000-0000-4000-8000-0000000033NN (secao 8 das convencoes). Idempotente: so insere o par
-- (conta, estudo) que ainda nao tem vinculo, entao nao duplica o que a V8_33_2 ou a API ja criaram.
-- T177: a secao 3 cria os estudos "Demo - Papeis por estudo A/B" (3301, 3302) e a conta de dois papeis.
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

-- 3. T177 (RQ-T177-01): a conta de dois papeis e os estudos "Demo - Papeis por estudo A" e "B" (secao 8 das convencoes).
-- demo.doispapeis@clinicalstudy.test (perfil PESQUISADOR): PESQUISADOR no A (responsavel) e PARTICIPANTE no B, como o
-- CAND-001 "Pessoa Ipsilon (Ficticia)", incluido em D-2, com duas visitas futuras (D+3 10:00 e D+10 10:00). O
-- responsavel do B e o demo.pesquisador@, que nao tem vinculo no A (e por isso nao o ve). Ids ...33NN: 01 A; 02 B;
-- 03 conta; 04-05 criterios; 06-08 visitas previstas; 09 candidato; 28-30 vinculos; 31 avaliacao; 32 resposta;
-- 33 consentimento; 34 participacao; 35-36 visitas agendadas; 37-38 historico. 11-27 sao os vinculos das secoes 1 e 2.
INSERT INTO usuarios (id, nome, email, senha, perfil, ativo)
SELECT CAST('d8500000-0000-4000-8000-000000003303' AS UUID), 'Pessoa de Dois Papeis Demo (Ficticia)', 'demo.doispapeis@clinicalstudy.test', c.senha, 'PESQUISADOR', TRUE
FROM usuarios c
WHERE c.email = 'demo.coordenador@clinicalstudy.test'
  AND NOT EXISTS (SELECT 1 FROM usuarios x WHERE x.email = 'demo.doispapeis@clinicalstudy.test');

INSERT INTO estudos (id, titulo, objetivo, responsavel_id, data_inicio, data_fim, limite_participantes, status)
SELECT v.id, v.titulo, v.objetivo, u.id, CAST(CURRENT_DATE - INTERVAL '20' DAY AS DATE),
       CAST(CURRENT_DATE + INTERVAL '120' DAY AS DATE), 6, 'EXECUCAO'
FROM (VALUES
    (CAST('d8500000-0000-4000-8000-000000003301' AS UUID), 'Demo - Papéis por estudo A', 'Demonstrar a conta que pesquisa neste estudo e participa de outro, apenas com dados ficticios.', 'demo.doispapeis@clinicalstudy.test'),
    (CAST('d8500000-0000-4000-8000-000000003302' AS UUID), 'Demo - Papéis por estudo B', 'Demonstrar a mesma conta como participante, vista so pelo aplicativo, apenas com dados ficticios.', 'demo.pesquisador@clinicalstudy.test')
) AS v(id, titulo, objetivo, responsavel)
JOIN usuarios u ON u.email = v.responsavel
WHERE NOT EXISTS (SELECT 1 FROM estudos e WHERE e.id = v.id);

INSERT INTO historico_status_estudo (id, estudo_id, estado_anterior, estado_novo, usuario_id, data_hora)
SELECT v.id, e.id, 'RECRUTAMENTO', 'EXECUCAO', e.responsavel_id, CAST(CURRENT_DATE AS TIMESTAMP) - INTERVAL '5' DAY + INTERVAL '9' HOUR
FROM (VALUES (CAST('d8500000-0000-4000-8000-000000003337' AS UUID), CAST('d8500000-0000-4000-8000-000000003301' AS UUID)), (CAST('d8500000-0000-4000-8000-000000003338' AS UUID), CAST('d8500000-0000-4000-8000-000000003302' AS UUID))) AS v(id, estudo)
JOIN estudos e ON e.id = v.estudo
WHERE NOT EXISTS (SELECT 1 FROM historico_status_estudo h WHERE h.id = v.id);

INSERT INTO criterios (id, estudo_id, tipo, titulo, descricao, peso, determinante)
SELECT v.id, v.estudo, 'INCLUSAO', 'Maioridade ficticia', 'Ter pelo menos dezoito anos completos.', 1.0, TRUE
FROM (VALUES (CAST('d8500000-0000-4000-8000-000000003304' AS UUID), CAST('d8500000-0000-4000-8000-000000003301' AS UUID)), (CAST('d8500000-0000-4000-8000-000000003305' AS UUID), CAST('d8500000-0000-4000-8000-000000003302' AS UUID))) AS v(id, estudo)
WHERE EXISTS (SELECT 1 FROM estudos e WHERE e.id = v.estudo)
  AND NOT EXISTS (SELECT 1 FROM criterios c WHERE c.id = v.id);

INSERT INTO visitas_planejadas (id, estudo_id, nome, dia_previsto, tolerancia, ordem)
SELECT v.id, v.estudo, v.nome, v.dia, v.tolerancia, v.ordem
FROM (VALUES
    (CAST('d8500000-0000-4000-8000-000000003306' AS UUID), CAST('d8500000-0000-4000-8000-000000003301' AS UUID), 'Triagem', 0, 3, 1),
    (CAST('d8500000-0000-4000-8000-000000003307' AS UUID), CAST('d8500000-0000-4000-8000-000000003302' AS UUID), 'Retorno 5 dias', 5, 2, 1),
    (CAST('d8500000-0000-4000-8000-000000003308' AS UUID), CAST('d8500000-0000-4000-8000-000000003302' AS UUID), 'Retorno 12 dias', 12, 3, 2)
) AS v(id, estudo, nome, dia, tolerancia, ordem)
WHERE EXISTS (SELECT 1 FROM estudos e WHERE e.id = v.estudo)
  AND NOT EXISTS (SELECT 1 FROM visitas_planejadas p WHERE p.id = v.id);

-- CAND-001 do B: avaliacao aprovada, consentimento e inclusao em D-2, como no fluxo real de recrutamento
INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, contato, usuario_id, situacao)
SELECT CAST('d8500000-0000-4000-8000-000000003309' AS UUID), CAST('d8500000-0000-4000-8000-000000003302' AS UUID), 'CAND-001', 'Pessoa Ípsilon (Ficticia)', DATE '1988-04-12', NULL, NULL, 'INCLUIDO'
WHERE EXISTS (SELECT 1 FROM estudos e WHERE e.id = CAST('d8500000-0000-4000-8000-000000003302' AS UUID))
  AND NOT EXISTS (SELECT 1 FROM candidatos c WHERE c.id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID));

INSERT INTO avaliacoes_elegibilidade (id, candidato_id, data_avaliacao, avaliador_id, resultado, pontuacao, vigente)
SELECT CAST('d8500000-0000-4000-8000-000000003331' AS UUID), CAST('d8500000-0000-4000-8000-000000003309' AS UUID), CAST(CURRENT_DATE AS TIMESTAMP) - INTERVAL '3' DAY + INTERVAL '10' HOUR, u.id, 'APROVADO', 1, TRUE
FROM usuarios u
WHERE u.email = 'demo.coordenador@clinicalstudy.test'
  AND EXISTS (SELECT 1 FROM candidatos c WHERE c.id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID))
  AND NOT EXISTS (SELECT 1 FROM avaliacoes_elegibilidade a WHERE a.candidato_id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID));

INSERT INTO respostas_avaliacao (id, avaliacao_id, criterio_id, aplica, observacao)
SELECT CAST('d8500000-0000-4000-8000-000000003332' AS UUID), CAST('d8500000-0000-4000-8000-000000003331' AS UUID), CAST('d8500000-0000-4000-8000-000000003305' AS UUID), TRUE, 'Resposta ficticia para demonstracao.'
WHERE EXISTS (SELECT 1 FROM avaliacoes_elegibilidade a WHERE a.id = CAST('d8500000-0000-4000-8000-000000003331' AS UUID))
  AND EXISTS (SELECT 1 FROM criterios c WHERE c.id = CAST('d8500000-0000-4000-8000-000000003305' AS UUID))
  AND NOT EXISTS (SELECT 1 FROM respostas_avaliacao r WHERE r.id = CAST('d8500000-0000-4000-8000-000000003332' AS UUID));

INSERT INTO consentimentos (id, candidato_id, data_hora, responsavel_id, versao_termo)
SELECT CAST('d8500000-0000-4000-8000-000000003333' AS UUID), CAST('d8500000-0000-4000-8000-000000003309' AS UUID), CAST(CURRENT_DATE AS TIMESTAMP) - INTERVAL '3' DAY + INTERVAL '11' HOUR, u.id, 'TCLE-SIMULADO v1'
FROM usuarios u
WHERE u.email = 'demo.coordenador@clinicalstudy.test'
  AND EXISTS (SELECT 1 FROM candidatos c WHERE c.id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID))
  AND NOT EXISTS (SELECT 1 FROM consentimentos c WHERE c.candidato_id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID));

INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id)
SELECT CAST('d8500000-0000-4000-8000-000000003334' AS UUID), CAST('d8500000-0000-4000-8000-000000003309' AS UUID), CAST('d8500000-0000-4000-8000-000000003302' AS UUID), CAST(CURRENT_DATE - INTERVAL '2' DAY AS DATE), u.id
FROM usuarios u
WHERE u.email = 'demo.coordenador@clinicalstudy.test'
  AND EXISTS (SELECT 1 FROM candidatos c WHERE c.id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID))
  AND NOT EXISTS (SELECT 1 FROM participacoes p WHERE p.candidato_id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID));

-- Conta do CAND-001 (indice uk_candidatos_usuario): so vincula se a conta ainda nao tiver outro candidato
UPDATE candidatos
SET usuario_id = (SELECT u.id FROM usuarios u WHERE u.email = 'demo.doispapeis@clinicalstudy.test')
WHERE id = CAST('d8500000-0000-4000-8000-000000003309' AS UUID)
  AND usuario_id IS NULL
  AND EXISTS (SELECT 1 FROM usuarios u WHERE u.email = 'demo.doispapeis@clinicalstudy.test')
  AND NOT EXISTS (SELECT 1 FROM candidatos c
                  WHERE c.usuario_id = (SELECT u.id FROM usuarios u WHERE u.email = 'demo.doispapeis@clinicalstudy.test'));

INSERT INTO visitas_agendadas (id, participacao_id, visita_planejada_id, data_hora_agendada, situacao,
                               data_hora_realizada, motivo, observacao, versao,
                               criado_por_id, criado_em, alterado_por_id, alterado_em)
SELECT v.id, CAST('d8500000-0000-4000-8000-000000003334' AS UUID), v.prevista, CAST(CURRENT_DATE AS TIMESTAMP) + v.dias * INTERVAL '1' DAY + INTERVAL '10' HOUR,
       'AGENDADA', NULL, NULL, NULL, 0, u.id, CURRENT_TIMESTAMP, u.id, CURRENT_TIMESTAMP
FROM (VALUES (CAST('d8500000-0000-4000-8000-000000003335' AS UUID), CAST('d8500000-0000-4000-8000-000000003307' AS UUID), 3), (CAST('d8500000-0000-4000-8000-000000003336' AS UUID), CAST('d8500000-0000-4000-8000-000000003308' AS UUID), 10)) AS v(id, prevista, dias)
JOIN usuarios u ON u.email = 'demo.coordenador@clinicalstudy.test'
WHERE EXISTS (SELECT 1 FROM participacoes p WHERE p.id = CAST('d8500000-0000-4000-8000-000000003334' AS UUID))
  AND NOT EXISTS (SELECT 1 FROM visitas_agendadas va WHERE va.participacao_id = CAST('d8500000-0000-4000-8000-000000003334' AS UUID)
                  AND va.visita_planejada_id = v.prevista);

-- Vinculos: PESQUISADOR no A e PARTICIPANTE no B para a conta de dois papeis; PESQUISADOR do responsavel no B
INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT v.id, u.id, e.id, v.papel, NULL, CURRENT_TIMESTAMP
FROM (VALUES
    (CAST('d8500000-0000-4000-8000-000000003328' AS UUID), 'demo.doispapeis@clinicalstudy.test', CAST('d8500000-0000-4000-8000-000000003301' AS UUID), 'PESQUISADOR'),
    (CAST('d8500000-0000-4000-8000-000000003329' AS UUID), 'demo.doispapeis@clinicalstudy.test', CAST('d8500000-0000-4000-8000-000000003302' AS UUID), 'PARTICIPANTE'),
    (CAST('d8500000-0000-4000-8000-000000003330' AS UUID), 'demo.pesquisador@clinicalstudy.test', CAST('d8500000-0000-4000-8000-000000003302' AS UUID), 'PESQUISADOR')
) AS v(id, email, estudo, papel)
JOIN usuarios u ON u.email = v.email
JOIN estudos e ON e.id = v.estudo
WHERE NOT EXISTS (SELECT 1 FROM vinculos_estudo x WHERE x.usuario_id = u.id AND x.estudo_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM vinculos_estudo x WHERE x.id = v.id);
