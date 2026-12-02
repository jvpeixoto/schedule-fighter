-- =====================================================================
-- Schedule Fighter - Entrega Final
-- Dados iniciais para testar o sistema.
-- Execute DEPOIS de 01_criar_tabelas.sql (banco vazio).
-- Se o banco já tiver dados de testes antigos, execute antes 02_limpar_dados.sql.
--
-- Contas criadas (e-mail / senha):
--   admin@schedulefighter.com  / admin123   (administrador)
--   carlos@schedulefighter.com / prof123    (professor)
--   ana@schedulefighter.com    / aluno123   (aluno)
-- As senhas ficam gravadas como hash SHA-256, nunca em texto puro.
-- =====================================================================

INSERT INTO modalidade (nome) VALUES
    ('Jiu-Jitsu'),
    ('Muay Thai'),
    ('Boxe'),
    ('Judô');

INSERT INTO usuario (nome, email, senha, telefone, tipo) VALUES
    ('Administrador', 'admin@schedulefighter.com',  '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '45999990000', 'ADMIN'),
    ('Carlos Silva',  'carlos@schedulefighter.com', '00624b02e1f9b996a3278f559d5d55313552ad2c0bafc82adfd975c12df61eaf',  '45999991111', 'PROFESSOR'),
    ('Ana Souza',     'ana@schedulefighter.com',    'fd5675ae2e933b4070e682938203dcbb978966909cf03f3d9c4f271ad1b3107b', '45999992222', 'ALUNO');

INSERT INTO professor (id_usuario, biografia, graduacao)
SELECT id_usuario, 'Professor há 10 anos, com foco em iniciantes.', 'Faixa preta'
FROM usuario WHERE email = 'carlos@schedulefighter.com';

INSERT INTO aluno (id_usuario, data_nascimento, graduacao)
SELECT id_usuario, DATE '2000-05-10', 'Faixa branca'
FROM usuario WHERE email = 'ana@schedulefighter.com';

-- O professor Carlos leciona Jiu-Jitsu e Muay Thai
INSERT INTO professor_modalidade (id_professor, id_modalidade)
SELECT p.id_professor, m.id_modalidade
FROM professor p, modalidade m
WHERE m.nome IN ('Jiu-Jitsu', 'Muay Thai');

INSERT INTO aula (id_professor, id_modalidade, titulo, descricao, duracao_minutos, valor, max_alunos)
SELECT p.id_professor, m.id_modalidade, 'Jiu-Jitsu para iniciantes',
       'Fundamentos de solo e defesa pessoal.', 60, 50.00, 10
FROM professor p, modalidade m
WHERE m.nome = 'Jiu-Jitsu';

INSERT INTO aula (id_professor, id_modalidade, titulo, descricao, duracao_minutos, valor, max_alunos)
SELECT p.id_professor, m.id_modalidade, 'Muay Thai intermediário',
       'Combinações de socos, chutes e joelhadas.', 90, 70.00, 2
FROM professor p, modalidade m
WHERE m.nome = 'Muay Thai';

-- Horários sempre a partir de hoje, para as aulas aparecerem na pesquisa do aluno
INSERT INTO disponibilidade (id_aula, data, hora_inicio, hora_fim)
SELECT id_aula, CURRENT_DATE + 7, TIME '19:00', TIME '20:00'
FROM aula WHERE titulo = 'Jiu-Jitsu para iniciantes';

INSERT INTO disponibilidade (id_aula, data, hora_inicio, hora_fim)
SELECT id_aula, CURRENT_DATE + 8, TIME '19:00', TIME '20:00'
FROM aula WHERE titulo = 'Jiu-Jitsu para iniciantes';

INSERT INTO disponibilidade (id_aula, data, hora_inicio, hora_fim)
SELECT id_aula, CURRENT_DATE + 9, TIME '18:00', TIME '19:30'
FROM aula WHERE titulo = 'Muay Thai intermediário';
