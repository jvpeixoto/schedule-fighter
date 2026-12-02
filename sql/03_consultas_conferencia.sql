
-- Schedule Fighter - Entrega 3
-- Consultas para conferir no pgAdmin o que a demonstração em Java inseriu.

SELECT * FROM modalidade;
SELECT * FROM usuario;
SELECT * FROM professor;
SELECT * FROM aluno;
SELECT * FROM professor_modalidade;
SELECT * FROM aula;
SELECT * FROM disponibilidade;
SELECT * FROM agendamento;
SELECT * FROM pagamento;

-- Aulas com o nome do professor, a modalidade e os horários
SELECT a.titulo, m.nome AS modalidade, u.nome AS professor,
       d.data, d.hora_inicio, d.hora_fim
FROM aula a
JOIN modalidade m ON m.id_modalidade = a.id_modalidade
JOIN professor p ON p.id_professor = a.id_professor
JOIN usuario u ON u.id_usuario = p.id_usuario
JOIN disponibilidade d ON d.id_aula = a.id_aula;

-- Agendamentos com o nome do aluno e a situação do pagamento
SELECT u.nome AS aluno, a.titulo, ag.status AS status_agendamento,
       pg.valor, pg.status AS status_pagamento
FROM agendamento ag
JOIN aluno al ON al.id_aluno = ag.id_aluno
JOIN usuario u ON u.id_usuario = al.id_usuario
JOIN disponibilidade d ON d.id_disponibilidade = ag.id_disponibilidade
JOIN aula a ON a.id_aula = d.id_aula
JOIN pagamento pg ON pg.id_agendamento = ag.id_agendamento;
