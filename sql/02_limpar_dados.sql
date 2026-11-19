-- Schedule Fighter - Entrega 3
-- Apaga TODOS os dados das tabelas e reinicia os ids (1, 2, 3...).
-- As tabelas continuam existindo. Use antes de rodar a demonstração de novo.

TRUNCATE TABLE pagamento, agendamento, disponibilidade, aula,
               professor_modalidade, modalidade, professor, aluno, usuario
RESTART IDENTITY CASCADE;
