# Comparativo entre JDBC e JPA/Hibernate

Este documento compara as duas formas de persistência que existem no projeto, usando como
referência as classes reais:

- `modules.livro.dao.LivroDAOJDBC`: JDBC puro (abordagem da 1ª entrega)
- `modules.livro.dao.LivroDAOJPA`: JPA com Hibernate (2ª entrega)

As duas implementam a mesma interface `LivroDAO` e passam pelo **mesmo conjunto de testes**
(`LivroDAOContratoTest`). Isso mostra que o resultado é o mesmo; o que muda é *como* se chega nele.

---

## Visão lado a lado

| Aspecto | JDBC (`LivroDAOJDBC`) | JPA/Hibernate (`LivroDAOJPA`) |
|---|---|---|
| Unidade de trabalho | `Connection` + `PreparedStatement` | `EntityManager` + `EntityTransaction` |
| SQL | Escrito à mão em cada método | Gerado pelo Hibernate a partir das anotações |
| Consultas | SQL sobre **tabelas e colunas** (`WHERE quantidade_disponivel > 0`) | JPQL sobre **classes e atributos** (`WHERE l.quantidadeDisponivel > 0`) |
| Conversão linha → objeto | Manual, coluna por coluna (`mapear(ResultSet)`) | Automática (mapeamento `@Entity`/`@Column`) |
| Inserir | `INSERT ...` + `setString/setInt` + `getGeneratedKeys()` | `em.persist(livro)` |
| Atualizar | `UPDATE ... SET` com todos os campos | `em.merge(livro)` ou só alterar o objeto gerenciado (*dirty checking*) |
| Excluir | `DELETE FROM livro WHERE id = ?` | `em.remove(em.find(...))` |
| Buscar por ID | `SELECT ... WHERE id = ?` + mapear | `em.find(Livro.class, id)` |
| Criação de tabelas | DDL manual (`FactoryConnection.inicializarSchemaJDBC`) | `hibernate.hbm2ddl.auto=update` |
| Nulos | `rs.wasNull()`, `ps.setNull(...)` | Transparente (`Integer anoPublicacao`) |
| Relacionamentos | JOIN manual e montagem dos objetos | `@ManyToOne` + `JOIN FETCH` |
| Erros | `SQLException` (checked) | `PersistenceException` (unchecked) |
| Linhas de código do DAO de livro | ~160 | ~170, mas sem SQL nem conversões; a maior parte é o padrão `begin/commit/rollback/close` e comentários |

Exemplo: o mesmo "listar disponíveis" nas duas abordagens:

```java
// JDBC
"SELECT id, titulo, autor, isbn, editora, ano_publicacao, quantidade_total, quantidade_disponivel"
 + " FROM livro WHERE quantidade_disponivel > 0 ORDER BY titulo"
// ... + loop no ResultSet chamando mapear(rs) para cada linha

// JPA
em.createQuery("SELECT l FROM Livro l WHERE l.quantidadeDisponivel > 0 ORDER BY l.titulo", Livro.class)
  .getResultList();
```

O registro de empréstimo deixa a diferença ainda mais clara. Em JPA (`EmprestimoDAOJPA`):

```java
tx.begin();
Livro livro = em.find(Livro.class, livroId, LockModeType.PESSIMISTIC_WRITE);
livro.emprestarExemplar();          // só altera o objeto Java
em.persist(new Emprestimo(livro, usuario, data, prevista));
tx.commit();                        // Hibernate gera INSERT emprestimo + UPDATE livro
```

Em JDBC seria necessário desligar o auto-commit, escrever `SELECT ... FOR UPDATE`, `UPDATE livro`,
`INSERT INTO emprestimo`, ler a chave gerada, chamar `commit()`/`rollback()` e fechar tudo à mão.

---

## Respostas às questões

### 1. Qual a principal diferença entre JDBC e JPA?

**JDBC** é uma API de baixo nível para executar SQL: o programador trabalha com conexões,
comandos e `ResultSet`, ou seja, **pensa em tabelas e linhas** e faz sozinho a tradução para objetos.

**JPA** é uma *especificação* de mapeamento objeto-relacional (ORM): o programador descreve, por
anotações, como as classes correspondem às tabelas e passa a **pensar em objetos**
(`persist`, `find`, `merge`, `remove`, JPQL). A tradução para SQL fica com o framework.
JPA usa JDBC por baixo; ela não substitui o JDBC, ela o encapsula.

### 2. Qual a função do Hibernate na implementação do JPA?

JPA é só um conjunto de interfaces e anotações (`jakarta.persistence.*`), sem código que execute
nada. O **Hibernate é o provedor (implementação)** dessa especificação: lê o `persistence.xml` e as
anotações, cria o `EntityManagerFactory`, gerencia o contexto de persistência, gera o SQL específico
do banco (dialeto MySQL), traduz JPQL para SQL, controla cache de primeiro nível, *dirty checking*,
carregamento *lazy* e cria/atualiza as tabelas (`hbm2ddl`). No projeto ele é configurado em
`<provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>`. Como o código usa apenas
`jakarta.persistence`, seria possível trocar por outro provedor (ex.: EclipseLink) sem alterar os DAOs.

### 3. Quais são as vantagens de utilizar JPA/Hibernate?

- **Menos código repetitivo**: sem SQL de CRUD, sem `ResultSet`, sem `setXxx` por parâmetro.
- **Foco no domínio**: regras ficam nos objetos (`livro.emprestarExemplar()`), e a persistência
  acompanha automaticamente (*dirty checking*).
- **Portabilidade entre bancos**: o dialeto gera o SQL adequado (MySQL, H2, PostgreSQL...). Os
  testes do projeto rodam a mesma entidade no H2 e a aplicação roda no MySQL sem mudar código.
- **Relacionamentos** declarativos (`@ManyToOne`, `@OneToMany`) e consultas que navegam por eles
  (`e.usuario.id`, `JOIN FETCH e.livro`).
- **JPQL orientada a objetos**, verificada contra o modelo, com parâmetros nomeados (proteção
  contra SQL injection).
- **Geração/atualização do esquema** a partir das entidades.
- **Recursos prontos**: cache de 1º nível, *lazy loading*, *locking* otimista/pessimista, validação
  do mapeamento na inicialização.

### 4. Quais responsabilidades deixam de ser realizadas manualmente quando utilizamos um ORM?

- Escrever o SQL de `INSERT`, `UPDATE`, `DELETE` e `SELECT` por ID.
- Converter cada linha do `ResultSet` em objeto, e cada atributo em parâmetro do `PreparedStatement`.
- Tratar nulos e conversão de tipos (`LocalDate` ↔ `DATE`, `enum` ↔ `VARCHAR`, `Integer` nulo).
- Recuperar a chave gerada (`getGeneratedKeys`) e preenchê-la no objeto.
- Detectar o que mudou e gerar o `UPDATE` correspondente (*dirty checking*).
- Montar objetos relacionados a partir de JOINs (Emprestimo → Livro, Usuario).
- Criar e manter a estrutura das tabelas (DDL).
- Adaptar o SQL às particularidades de cada banco (dialeto).
- Abrir/fechar `PreparedStatement`/`ResultSet` (a conexão é obtida e devolvida pelo provedor;
  o programador cuida apenas do `EntityManager` e da transação).

### 5. Em quais situações JDBC pode ser mais adequado que JPA?

- **Relatórios e consultas complexas** com SQL específico do banco (funções analíticas, *window
  functions*, CTEs, *hints*), onde o SQL escrito à mão é mais claro e performático.
- **Processamento em lote de grande volume** (importações de milhões de linhas, `batch insert`),
  em que o contexto de persistência do ORM consome memória e adiciona sobrecarga.
- **Aplicações muito pequenas ou scripts** com poucas tabelas, onde configurar um ORM não compensa.
- **Bancos legados** com esquema que não se encaixa bem em entidades (sem chave primária, muitas
  *stored procedures*).
- Quando se precisa de **controle total e previsível** do SQL executado e do momento em que ele
  roda (sistemas com requisitos rígidos de desempenho).
- Ambientes com restrição de memória/tempo de inicialização, já que o Hibernate tem custo de
  *startup* (o `EntityManagerFactory` é pesado).

Na prática, os dois convivem bem: JPA para o CRUD e o domínio, JDBC (ou consultas nativas) para
pontos específicos.

### 6. O padrão DAO continua sendo útil quando utilizamos JPA? Justifique.

**Sim.** O `EntityManager` já é uma espécie de "DAO genérico", mas o padrão DAO continua
cumprindo papéis que ele sozinho não cumpre:

1. **Isola a tecnologia**: controllers e telas dependem de `LivroDAO`, não de `EntityManager`.
   Foi isso que permitiu manter `LivroDAOJDBC` e `LivroDAOJPA` lado a lado e trocar entre eles
   com uma configuração (`-Dbiblioteca.persistencia=JDBC`), sem alterar a interface gráfica.
2. **Centraliza o ciclo de vida** do `EntityManager` e das transações (`begin/commit/rollback/close`)
   em um só lugar, em vez de espalhar isso pela view/controller.
3. **Dá nome às consultas** do domínio (`listarDisponiveis()`, `listarEmAberto()`,
   `atualizarAtrasados()`), escondendo o JPQL.
4. **Traduz exceções** (`PersistenceException`/`SQLException` → `DAOException`).
5. **Facilita testes**: os testes injetam um `EntityManagerFactory` de H2 nos DAOs, e o mesmo
   contrato é verificado nas duas implementações.

O que muda com JPA é que o DAO fica **mais fino**: deixa de conter SQL e mapeamento e passa a
conter basicamente controle de transação e consultas JPQL.
