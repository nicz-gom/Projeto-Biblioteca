# Alterações realizadas na arquitetura (2ª entrega)

## 1. Ponto de partida

O repositório da 1ª entrega continha a estrutura MVC criada no NetBeans (projeto Ant), mas as
classes ainda estavam vazias (`MainModel`, `mainDAO`, `FactoryConnection`, `DatabaseMain`), e havia o
código-fonte do MySQL Connector/J copiado para dentro do projeto. Nesta entrega o sistema foi
implementado de ponta a ponta, preservando os pacotes e nomes já existentes (`database`, `factory`,
`modules.*`, `projeto.biblioteca`).

## 2. Build: de Ant/NetBeans para Maven

| Antes | Depois |
|---|---|
| `build.xml`, `nbproject/`, biblioteca global "JDBC" configurada na IDE | `pom.xml` com as dependências declaradas |
| Fontes do Connector/J copiadas em `mysql-connector-j-8.1.0/` | Dependência `com.mysql:mysql-connector-j` |
| `src/` | `src/main/java`, `src/main/resources`, `src/test/java` (padrão Maven) |

Dependências (`pom.xml`):

- `org.hibernate.orm:hibernate-core` 6.6: implementação do JPA (traz a API `jakarta.persistence`)
- `com.mysql:mysql-connector-j`: driver JDBC do MySQL (usado pelo DAO JDBC e pelo Hibernate)
- `com.h2database:h2` e `junit-jupiter`: **somente testes** (banco em memória)

O NetBeans abre projetos Maven nativamente (*File → Open Project* na pasta que contém o `pom.xml`).

## 3. Camadas e pacotes

```
projeto.biblioteca        ProjetoBiblioteca (main da GUI), DemonstracaoJPA (main de console)
modules.main              MainView (menu)  ->  MainController (monta DAOs e controllers)
modules.livro             model/Livro (@Entity)  dao/LivroDAO, LivroDAOJDBC, LivroDAOJPA
                          controller/LivroController  view/LivroView
modules.usuario           model/Usuario (@Entity)  dao/UsuarioDAO, UsuarioDAOJPA
                          controller/UsuarioController  view/UsuarioView
modules.emprestimo        model/Emprestimo (@Entity), SituacaoEmprestimo  dao/EmprestimoDAO, EmprestimoDAOJPA
                          controller/EmprestimoController  view/EmprestimoView
factory                   FactoryConnection (JDBC), JPAUtil (JPA), DAOFactory, TipoPersistencia
database                  DatabaseMain (configuração de conexão), DAOException
util                      Conversor (texto -> tipos), Telas (utilitários Swing)
resources                 META-INF/persistence.xml, sql/schema.sql
```

Fluxo de uma operação:

```
View (Swing)  ->  Controller (valida/converte)  ->  XxxDAO (interface)
                                                     ├── XxxDAOJDBC  -> FactoryConnection -> MySQL
                                                     └── XxxDAOJPA   -> JPAUtil/EntityManager -> Hibernate -> MySQL
```

## 4. Independência da tecnologia de persistência

- **Views** só conhecem o seu controller. Nenhuma tela importa `java.sql` ou `jakarta.persistence`.
- **Controllers** recebem as **interfaces** (`LivroDAO`, `UsuarioDAO`, `EmprestimoDAO`) pelo
  construtor; não sabem qual implementação estão usando.
- **`DAOFactory`** é o único ponto que instancia classes concretas de DAO. A tecnologia dos
  livros é escolhida por configuração:

  ```
  -Dbiblioteca.persistencia=JPA    (padrão)
  -Dbiblioteca.persistencia=JDBC   (implementação da 1ª entrega)
  ```

  A tela principal mostra no rodapé qual está ativa.
- **`DAOException`** é a única exceção que sai da camada de persistência, seja a causa uma
  `SQLException` ou uma `PersistenceException`.
- `LivroDAOJDBC` foi **mantido** para comparação, como pedido no enunciado. Usuário e empréstimo
  (desafio extra) existem apenas em JPA.

## 5. JPA/Hibernate

- **`persistence.xml`**: unidade `bibliotecaPU`, `RESOURCE_LOCAL`, provedor Hibernate, entidades
  listadas, conexão MySQL, `hbm2ddl.auto=update` e `show_sql=true`.
- **`JPAUtil`**: um único `EntityManagerFactory` por aplicação (é caro de criar), fechado ao sair
  (*shutdown hook*).
- **DAOs JPA**: um `EntityManager` por operação. Escritas usam `begin()` → operação →
  `commit()`, com `rollback()` no `catch` e `close()` no `finally`. As entidades retornadas ficam
  *detached* e são usadas pela tela.
- **`DatabaseMain`**: permite trocar URL/usuário/senha por `-Ddb.url`, `-Ddb.user`,
  `-Ddb.password` (ou variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`), valendo tanto para JDBC quanto
  para JPA.

### Mapeamento

| Entidade | Tabela | Destaques |
|---|---|---|
| `Livro` | `livro` | `@Id @GeneratedValue(IDENTITY)`, `@Column(name="ano_publicacao")`, `isbn` único, `quantidade_total` / `quantidade_disponivel` |
| `Usuario` | `usuario` | `email` único |
| `Emprestimo` | `emprestimo` | `@ManyToOne` para `Livro` (`livro_id`) e `Usuario` (`usuario_id`), datas `LocalDate`, `@Enumerated(STRING)` para a situação |

## 6. Desafio extra: empréstimos

- **Registrar empréstimo** (`EmprestimoDAOJPA.registrarEmprestimo`): em uma única transação,
  bloqueia o livro (`PESSIMISTIC_WRITE`), verifica se há exemplar, decrementa
  `quantidadeDisponivel` e persiste o `Emprestimo` com situação `ATIVO`. Se não houver exemplar
  disponível, a transação é desfeita.
- **Registrar devolução**: grava a data efetiva, muda a situação para `DEVOLVIDO` e devolve o
  exemplar ao acervo (o `UPDATE` do livro sai automaticamente por *dirty checking*).
- **Atrasos**: ao listar, um `UPDATE` em JPQL marca como `ATRASADO` os empréstimos ativos com data
  prevista vencida.
- **Consultas**: todos, em aberto, atrasados, devolvidos e por usuário, usando `JOIN FETCH`.
- **Regras de integridade**: livro/usuário com empréstimos registrados não pode ser excluído; a
  quantidade total de um livro não pode ficar menor que o número de exemplares emprestados.

## 7. Testes automatizados

`mvn test` executa 22 testes com H2 em memória, usando a **mesma** persistence-unit e as mesmas
entidades (só a conexão é trocada):

- `LivroDAOContratoTest`: o mesmo conjunto de testes rodando contra `LivroDAOJDBC` e `LivroDAOJPA`.
- `EmprestimoDAOJPATest`: empréstimo, falta de estoque com *rollback*, devolução, atrasos e consultas.
- `LivroControllerTest`: validações e regras de quantidade/exclusão.
