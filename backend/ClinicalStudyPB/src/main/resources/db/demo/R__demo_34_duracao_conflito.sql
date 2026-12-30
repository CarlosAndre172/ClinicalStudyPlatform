-- T184 / RF23: dados ficticios, carga aditiva e idempotente.
INSERT INTO estudos (id, titulo, objetivo, responsavel_id, data_inicio, data_fim, limite_participantes, status)
SELECT CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'Demo - Duração e conflito', 'Demonstrar RF23 com dados ficticios.', (SELECT id FROM usuarios WHERE email = 'demo.pesquisador@clinicalstudy.test'), CAST(CURRENT_DATE - INTERVAL '20' DAY AS DATE), CAST(CURRENT_DATE + INTERVAL '120' DAY AS DATE), 6, 'EXECUCAO'
WHERE NOT EXISTS (SELECT 1 FROM estudos WHERE id = CAST('d8500000-0000-4000-8000-000000003401' AS UUID));

INSERT INTO visitas_planejadas (id, estudo_id, nome, dia_previsto, tolerancia, ordem, duracao_minutos)
SELECT CAST('d8500000-0000-4000-8000-000000003402' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'Visita 60 minutos', 5, 2, 1, 60
WHERE NOT EXISTS (SELECT 1 FROM visitas_planejadas WHERE id = CAST('d8500000-0000-4000-8000-000000003402' AS UUID));

INSERT INTO visitas_planejadas (id, estudo_id, nome, dia_previsto, tolerancia, ordem, duracao_minutos)
SELECT CAST('d8500000-0000-4000-8000-000000003403' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'Visita 30 minutos', 6, 3, 2, 30
WHERE NOT EXISTS (SELECT 1 FROM visitas_planejadas WHERE id = CAST('d8500000-0000-4000-8000-000000003403' AS UUID));

INSERT INTO visitas_planejadas (id, estudo_id, nome, dia_previsto, tolerancia, ordem, duracao_minutos)
SELECT CAST('d8500000-0000-4000-8000-000000003420' AS UUID), CAST('d8500000-0000-4000-8000-000000003302' AS UUID), 'Retorno RF23', 6, 2, 3, 30
WHERE NOT EXISTS (SELECT 1 FROM visitas_planejadas WHERE id = CAST('d8500000-0000-4000-8000-000000003420' AS UUID));

INSERT INTO criterios (id, estudo_id, tipo, titulo, descricao, peso, determinante)
SELECT CAST('d8500000-0000-4000-8000-000000003404' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'INCLUSAO', 'Maioridade ficticia', 'Ter dezoito anos completos.', 1.0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM criterios WHERE id = CAST('d8500000-0000-4000-8000-000000003404' AS UUID));

INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, contato, usuario_id, situacao)
SELECT CAST('d8500000-0000-4000-8000-000000003405' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'CAND-001', 'Pessoa RF23 1 (Ficticia)', DATE '1988-04-12', NULL, NULL, 'INCLUIDO'
WHERE NOT EXISTS (SELECT 1 FROM candidatos WHERE id = CAST('d8500000-0000-4000-8000-000000003405' AS UUID));

INSERT INTO avaliacoes_elegibilidade (id, candidato_id, data_avaliacao, avaliador_id, resultado, pontuacao, vigente)
SELECT CAST('d8500000-0000-4000-8000-000000003411' AS UUID), CAST('d8500000-0000-4000-8000-000000003405' AS UUID), CURRENT_TIMESTAMP - INTERVAL '3' DAY, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), 'APROVADO', 1, TRUE
WHERE NOT EXISTS (SELECT 1 FROM avaliacoes_elegibilidade WHERE id = CAST('d8500000-0000-4000-8000-000000003411' AS UUID));

INSERT INTO respostas_avaliacao (id, avaliacao_id, criterio_id, aplica, observacao)
SELECT CAST('d8500000-0000-4000-8000-000000003414' AS UUID), CAST('d8500000-0000-4000-8000-000000003411' AS UUID), CAST('d8500000-0000-4000-8000-000000003404' AS UUID), TRUE, 'Resposta ficticia'
WHERE NOT EXISTS (SELECT 1 FROM respostas_avaliacao WHERE id = CAST('d8500000-0000-4000-8000-000000003414' AS UUID));

INSERT INTO consentimentos (id, candidato_id, data_hora, responsavel_id, versao_termo)
SELECT CAST('d8500000-0000-4000-8000-000000003417' AS UUID), CAST('d8500000-0000-4000-8000-000000003405' AS UUID), CURRENT_TIMESTAMP - INTERVAL '3' DAY, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), 'TCLE-SIMULADO v1'
WHERE NOT EXISTS (SELECT 1 FROM consentimentos WHERE id = CAST('d8500000-0000-4000-8000-000000003417' AS UUID));

INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id)
SELECT CAST('d8500000-0000-4000-8000-000000003408' AS UUID), CAST('d8500000-0000-4000-8000-000000003405' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), CAST(CURRENT_DATE - INTERVAL '2' DAY AS DATE), (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test')
WHERE NOT EXISTS (SELECT 1 FROM participacoes WHERE id = CAST('d8500000-0000-4000-8000-000000003408' AS UUID));

INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, contato, usuario_id, situacao)
SELECT CAST('d8500000-0000-4000-8000-000000003406' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'CAND-002', 'Pessoa RF23 2 (Ficticia)', DATE '1988-04-12', NULL, NULL, 'INCLUIDO'
WHERE NOT EXISTS (SELECT 1 FROM candidatos WHERE id = CAST('d8500000-0000-4000-8000-000000003406' AS UUID));

INSERT INTO avaliacoes_elegibilidade (id, candidato_id, data_avaliacao, avaliador_id, resultado, pontuacao, vigente)
SELECT CAST('d8500000-0000-4000-8000-000000003412' AS UUID), CAST('d8500000-0000-4000-8000-000000003406' AS UUID), CURRENT_TIMESTAMP - INTERVAL '3' DAY, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), 'APROVADO', 1, TRUE
WHERE NOT EXISTS (SELECT 1 FROM avaliacoes_elegibilidade WHERE id = CAST('d8500000-0000-4000-8000-000000003412' AS UUID));

INSERT INTO respostas_avaliacao (id, avaliacao_id, criterio_id, aplica, observacao)
SELECT CAST('d8500000-0000-4000-8000-000000003415' AS UUID), CAST('d8500000-0000-4000-8000-000000003412' AS UUID), CAST('d8500000-0000-4000-8000-000000003404' AS UUID), TRUE, 'Resposta ficticia'
WHERE NOT EXISTS (SELECT 1 FROM respostas_avaliacao WHERE id = CAST('d8500000-0000-4000-8000-000000003415' AS UUID));

INSERT INTO consentimentos (id, candidato_id, data_hora, responsavel_id, versao_termo)
SELECT CAST('d8500000-0000-4000-8000-000000003418' AS UUID), CAST('d8500000-0000-4000-8000-000000003406' AS UUID), CURRENT_TIMESTAMP - INTERVAL '3' DAY, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), 'TCLE-SIMULADO v1'
WHERE NOT EXISTS (SELECT 1 FROM consentimentos WHERE id = CAST('d8500000-0000-4000-8000-000000003418' AS UUID));

INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id)
SELECT CAST('d8500000-0000-4000-8000-000000003409' AS UUID), CAST('d8500000-0000-4000-8000-000000003406' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), CAST(CURRENT_DATE - INTERVAL '2' DAY AS DATE), (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test')
WHERE NOT EXISTS (SELECT 1 FROM participacoes WHERE id = CAST('d8500000-0000-4000-8000-000000003409' AS UUID));

INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, contato, usuario_id, situacao)
SELECT CAST('d8500000-0000-4000-8000-000000003407' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'CAND-003', 'Pessoa RF23 3 (Ficticia)', DATE '1988-04-12', NULL, (SELECT id FROM usuarios WHERE email = 'demo.doispapeis@clinicalstudy.test'), 'INCLUIDO'
WHERE NOT EXISTS (SELECT 1 FROM candidatos WHERE id = CAST('d8500000-0000-4000-8000-000000003407' AS UUID));

INSERT INTO avaliacoes_elegibilidade (id, candidato_id, data_avaliacao, avaliador_id, resultado, pontuacao, vigente)
SELECT CAST('d8500000-0000-4000-8000-000000003413' AS UUID), CAST('d8500000-0000-4000-8000-000000003407' AS UUID), CURRENT_TIMESTAMP - INTERVAL '3' DAY, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), 'APROVADO', 1, TRUE
WHERE NOT EXISTS (SELECT 1 FROM avaliacoes_elegibilidade WHERE id = CAST('d8500000-0000-4000-8000-000000003413' AS UUID));

INSERT INTO respostas_avaliacao (id, avaliacao_id, criterio_id, aplica, observacao)
SELECT CAST('d8500000-0000-4000-8000-000000003416' AS UUID), CAST('d8500000-0000-4000-8000-000000003413' AS UUID), CAST('d8500000-0000-4000-8000-000000003404' AS UUID), TRUE, 'Resposta ficticia'
WHERE NOT EXISTS (SELECT 1 FROM respostas_avaliacao WHERE id = CAST('d8500000-0000-4000-8000-000000003416' AS UUID));

INSERT INTO consentimentos (id, candidato_id, data_hora, responsavel_id, versao_termo)
SELECT CAST('d8500000-0000-4000-8000-000000003419' AS UUID), CAST('d8500000-0000-4000-8000-000000003407' AS UUID), CURRENT_TIMESTAMP - INTERVAL '3' DAY, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), 'TCLE-SIMULADO v1'
WHERE NOT EXISTS (SELECT 1 FROM consentimentos WHERE id = CAST('d8500000-0000-4000-8000-000000003419' AS UUID));

INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id)
SELECT CAST('d8500000-0000-4000-8000-000000003410' AS UUID), CAST('d8500000-0000-4000-8000-000000003407' AS UUID), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), CAST(CURRENT_DATE - INTERVAL '2' DAY AS DATE), (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test')
WHERE NOT EXISTS (SELECT 1 FROM participacoes WHERE id = CAST('d8500000-0000-4000-8000-000000003410' AS UUID));

INSERT INTO visitas_agendadas (id, participacao_id, visita_planejada_id, data_hora_agendada, situacao, data_hora_realizada, motivo, observacao, versao, criado_por_id, criado_em, alterado_por_id, alterado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003421' AS UUID), CAST('d8500000-0000-4000-8000-000000003408' AS UUID), CAST('d8500000-0000-4000-8000-000000003402' AS UUID), CAST(CURRENT_DATE AS TIMESTAMP) + INTERVAL '3' DAY + INTERVAL '10' HOUR, 'AGENDADA', NULL, NULL, NULL, 0, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), CURRENT_TIMESTAMP, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM visitas_agendadas WHERE participacao_id = CAST('d8500000-0000-4000-8000-000000003408' AS UUID) AND visita_planejada_id = CAST('d8500000-0000-4000-8000-000000003402' AS UUID));

INSERT INTO visitas_agendadas (id, participacao_id, visita_planejada_id, data_hora_agendada, situacao, data_hora_realizada, motivo, observacao, versao, criado_por_id, criado_em, alterado_por_id, alterado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003422' AS UUID), CAST('d8500000-0000-4000-8000-000000003409' AS UUID), CAST('d8500000-0000-4000-8000-000000003402' AS UUID), CAST(CURRENT_DATE AS TIMESTAMP) + INTERVAL '3' DAY + INTERVAL '10' HOUR, 'CANCELADA', NULL, 'Cancelamento ficticio', NULL, 0, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), CURRENT_TIMESTAMP, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM visitas_agendadas WHERE participacao_id = CAST('d8500000-0000-4000-8000-000000003409' AS UUID) AND visita_planejada_id = CAST('d8500000-0000-4000-8000-000000003402' AS UUID));

INSERT INTO visitas_agendadas (id, participacao_id, visita_planejada_id, data_hora_agendada, situacao, data_hora_realizada, motivo, observacao, versao, criado_por_id, criado_em, alterado_por_id, alterado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003423' AS UUID), CAST('d8500000-0000-4000-8000-000000003334' AS UUID), CAST('d8500000-0000-4000-8000-000000003420' AS UUID), (SELECT data_hora_agendada FROM visitas_agendadas WHERE id = CAST('d8500000-0000-4000-8000-000000003335' AS UUID)) + INTERVAL '1' DAY + INTERVAL '30' MINUTE, 'AGENDADA', NULL, NULL, NULL, 0, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), CURRENT_TIMESTAMP, (SELECT id FROM usuarios WHERE email = 'demo.coordenador@clinicalstudy.test'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM visitas_agendadas WHERE participacao_id = CAST('d8500000-0000-4000-8000-000000003334' AS UUID) AND visita_planejada_id = CAST('d8500000-0000-4000-8000-000000003420' AS UUID));

INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003424' AS UUID), (SELECT id FROM usuarios WHERE email = 'demo.pesquisador@clinicalstudy.test'), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM vinculos_estudo WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'demo.pesquisador@clinicalstudy.test') AND estudo_id = CAST('d8500000-0000-4000-8000-000000003401' AS UUID));

INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003425' AS UUID), (SELECT id FROM usuarios WHERE email = 'pesquisador@clinicalstudy.test'), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'PESQUISADOR', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM vinculos_estudo WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'pesquisador@clinicalstudy.test') AND estudo_id = CAST('d8500000-0000-4000-8000-000000003401' AS UUID));

INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_por_id, criado_em)
SELECT CAST('d8500000-0000-4000-8000-000000003426' AS UUID), (SELECT id FROM usuarios WHERE email = 'demo.doispapeis@clinicalstudy.test'), CAST('d8500000-0000-4000-8000-000000003401' AS UUID), 'PARTICIPANTE', NULL, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM vinculos_estudo WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'demo.doispapeis@clinicalstudy.test') AND estudo_id = CAST('d8500000-0000-4000-8000-000000003401' AS UUID));
