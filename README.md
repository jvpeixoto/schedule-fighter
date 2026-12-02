# Schedule Fighter

Sistema de agendamento de aulas de artes marciais, em Java (Swing) com banco PostgreSQL acessado por JDBC.
Avaliação Bimestral de Programação Orientada a Objetos - Faculdade Senac Cascavel.

## Visão geral
O aluno pesquisa aulas, agenda um horário, cancela se precisar e paga. O professor informa as modalidades
que leciona, cadastra aulas e horários e vê quem está agendado. O administrador mantém as modalidades,
os usuários e acompanha os pagamentos. O modelo de dados (DER) é o da Entrega 1, **sem alterações**.

## Como executar
1. Coloque o driver JDBC do PostgreSQL (`postgresql-42.x.x.jar`) na pasta `lib`.
2. Crie o banco no PostgreSQL e execute, nesta ordem, na Query Tool do pgAdmin:
   - `sql/01_criar_tabelas.sql` (cria as tabelas)
   - `sql/04_dados_iniciais.sql` (dados de teste)
   - Se já houver dados antigos, execute `sql/02_limpar_dados.sql` antes do 04.
3. Em `src/br/com/schedulefighter/conexao/ConexaoFactory.java`, ajuste o nome do banco na URL e a senha.
4. Execute a classe `br.com.schedulefighter.app.App` (abre a tela de login).

Contas de teste (criadas pelo `04_dados_iniciais.sql`):

| Tipo | E-mail | Senha |
|------|--------|-------|
| Administrador | admin@schedulefighter.com | admin123 |
| Professor | carlos@schedulefighter.com | prof123 |
| Aluno | ana@schedulefighter.com | aluno123 |

## Organização do código
```
src/br/com/schedulefighter/
├── app/        App (abre o sistema), Main (teste de conexão), DemoPersistencia (teste dos DAOs)
├── visao/      telas Swing (login, cadastro, janela principal e uma aba por funcionalidade)
├── servico/    regras de negócio (UsuarioServico, AulaServico, AgendamentoServico)
├── dao/        acesso ao banco com JDBC e PreparedStatement (um DAO por tabela + PesquisaDAO)
├── modelo/     classes das entidades (uma por tabela do DER)
├── conexao/    ConexaoFactory (abre a conexão JDBC)
├── excecao/    RegraNegocioException (erros de regra de negócio, com mensagem para o usuário)
└── util/       SenhaUtil (hash SHA-256), Validador, TratadorErro (erros do banco em português)
```
Fluxo de uma ação: **tela (visao) -> serviço (regras) -> DAO (SQL) -> banco**.

## Requisitos funcionais e onde estão
| Requisito | Tela / aba | Perfil |
|-----------|-----------|--------|
| RF01 cadastro e login | TelaLogin, TelaCadastro | todos |
| RF02 CRUD de modalidades | PainelModalidades | admin |
| RF03 modalidades do professor | PainelMinhasModalidades | professor |
| RF04 aulas (cadastrar, consultar, alterar, desativar) | PainelAulas | professor |
| RF05 datas e horários (cadastrar, alterar, excluir) | PainelHorarios | professor |
| RF06 pesquisa por modalidade, professor e data | PainelPesquisaAulas | aluno |
| RF07 agendar horário | PainelPesquisaAulas + AgendamentoServico | aluno |
| RF08 bloquear horário lotado | AgendamentoDAO.agendarComPagamento | aluno |
| RF09 cancelar e ver histórico | PainelMeusAgendamentos | aluno |
| RF10 registrar pagamento | PainelMeusAgendamentos + PagamentoDAO | aluno |
| RF11 lista de alunos por horário | PainelAgendados | professor |
| RF12 perfil do professor | PainelPerfilProfessor (professor edita; aluno consulta na pesquisa) | professor / aluno |
| RF13 usuários e pagamentos | PainelUsuarios, PainelPagamentos | admin |

## Regras de negócio e onde são garantidas
| Regra | Onde |
|-------|------|
| RN01 limite de alunos por horário | AgendamentoDAO (dentro de uma transação, com o horário travado) |
| RN02 não agendar o mesmo horário duas vezes | AgendamentoDAO e `UNIQUE (id_aluno, id_disponibilidade)` |
| RN03 aula desativada não aparece na pesquisa | PesquisaDAO (`WHERE a.ativa = TRUE`) e AgendamentoServico |
| RN04 professor só cria aula em modalidade que leciona | AulaServico |
| RN05 e-mail único | UsuarioServico e `UNIQUE` em `usuario.email` |
| RN06 agendar só horários futuros | AgendamentoServico e PesquisaDAO |

## Decisões de projeto
- **JDBC puro com PreparedStatement** em todos os comandos SQL (evita SQL injection).
- **Transações** (`commit`/`rollback`) quando mais de uma tabela é alterada: cadastro de usuário com perfil,
  agendamento com pagamento, cancelamento, registro de pagamento e exclusão de usuário.
- **Senha com hash SHA-256**; o banco nunca guarda a senha digitada.
- **Mensagens compreensíveis:** erros de regra viram `RegraNegocioException`; erros do banco (`SQLException`)
  são traduzidos pelo `TratadorErro` a partir do código `SQLState` do PostgreSQL.
- **Chaves estrangeiras como `int`** nas classes do modelo, igual às colunas do banco.

## Limitações conhecidas
- O hash SHA-256 não usa "sal" (salt); um sistema real usaria bcrypt ou similar.
- Valores em dinheiro usam `double` por simplicidade; o ideal é `BigDecimal`.
- A senha do banco fica escrita no `ConexaoFactory`; o ideal é um arquivo de configuração fora do Git.
