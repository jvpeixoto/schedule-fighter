# Schedule Fighter

Sistema de agendamento de aulas de artes marciais (Java + JDBC + PostgreSQL).
Avaliação Bimestral de POO - Faculdade Senac Cascavel.

## Entrega 2 - Estrutura do projeto
- `sql/01_criar_tabelas.sql`: criação das 9 tabelas (PK, FK, UNIQUE e CHECK)
- `src/br/com/schedulefighter/modelo`: uma classe para cada entidade do DER
- `src/br/com/schedulefighter/conexao/ConexaoFactory.java`: conexão JDBC
- `src/br/com/schedulefighter/app/Main.java`: teste da conexão

## Entrega 3 - Persistência inicial
- `src/br/com/schedulefighter/dao`: um DAO para cada tabela, com `inserir`, `listar` e `buscarPorId`
  (JDBC com `PreparedStatement`; converte objeto Java em registro e registro em objeto)
- `src/br/com/schedulefighter/app/DemoPersistencia.java`: insere dados de teste e consulta
- `sql/02_limpar_dados.sql`: apaga os dados para repetir a demonstração
- `sql/03_consultas_conferencia.sql`: consultas para conferir os dados no pgAdmin

## Como executar
1. Coloque o driver JDBC do PostgreSQL (`postgresql-42.x.x.jar`) na pasta `lib`.
2. Crie o banco `schedule_fighter` e execute `sql/01_criar_tabelas.sql`.
3. Em `ConexaoFactory.java`, coloque a senha do seu PostgreSQL.
4. Execute `Main` (teste da conexão) e depois `DemoPersistencia` (inserção e consulta).
