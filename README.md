# Schedule Fighter - Entrega 2

Sistema de agendamento de aulas de artes marciais (Java + JDBC + PostgreSQL).

## Conteúdo
- `sql/01_criar_tabelas.sql`: criação das 9 tabelas (PK, FK, UNIQUE e CHECK)
- `src/br/com/schedulefighter/modelo`: uma classe para cada entidade do DER
- `src/br/com/schedulefighter/conexao/ConexaoFactory.java`: conexão JDBC
- `src/br/com/schedulefighter/app/Main.java`: teste da conexão
- `lib/`: coloque aqui o driver `postgresql-42.x.x.jar`

## Como executar
1. Coloque o driver JDBC do PostgreSQL na pasta `lib`.
2. Crie o banco `schedule_fighter` e execute `sql/01_criar_tabelas.sql`.
3. Em `ConexaoFactory.java`, troque a senha.
4. Execute a classe `Main`.
