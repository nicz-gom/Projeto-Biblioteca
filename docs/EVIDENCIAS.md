# Evidências de funcionamento

## 1. Testes automatizados (H2 em memória)

Comando, executado na pasta `Projeto-Biblioteca/`:

```
mvn test
```

Resultado obtido:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in modules.emprestimo.dao.EmprestimoDAOJPATest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in modules.livro.controller.LivroControllerTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in modules.livro.dao.LivroDAOJDBCTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in modules.livro.dao.LivroDAOJPATest
[INFO] Tests run: 22, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

> No log aparece uma linha `ERROR: Unique index or primary key violation ... ISBN`. Ela é esperada:
> é o teste `isbnDuplicadoGeraDAOException`, que tenta gravar dois livros com o mesmo ISBN.

O que cada grupo comprova:

| Requisito | Teste |
|---|---|
| Cadastrar com `EntityManager` | `cadastraEConsultaPorId` |
| Listar | `listaOrdenadoPorTitulo` |
| Consultar pelo ID | `cadastraEConsultaPorId`, `buscarIdInexistenteRetornaNulo` |
| Atualizar | `atualizaLivro` |
| Excluir | `excluiLivro` |
| Consultas JPQL | `consultasPorTituloAutorEDisponibilidade` |
| Transação / *rollback* | `semExemplarDisponivelFazRollback`, `isbnDuplicadoGeraDAOException` |
| JDBC e JPA intercambiáveis | mesma classe `LivroDAOContratoTest` nas duas implementações |
| Empréstimo, devolução e acervo | `EmprestimoDAOJPATest` |

## 2. Demonstração em console com MySQL (SQL gerado pelo Hibernate)

Com o MySQL rodando:

```
mvn compile exec:java -Dexec.mainClass=projeto.biblioteca.DemonstracaoJPA
```

A classe executa, em ordem: cadastro, busca por ID, atualização, listagem, consultas JPQL,
empréstimo, devolução, consulta de empréstimos e exclusão. Como `hibernate.show_sql=true`, cada
passo mostra o SQL gerado (ex.: `insert into livro (...)`, `update livro set ...`). **Tire um print
dessa saída** para o relatório.

## 3. Interface gráfica

```
mvn compile exec:java
```

Sugestão de prints para o relatório:

1. Tela principal (rodapé mostrando "Persistência de livros: JPA/Hibernate").
2. Tela de livros após cadastrar alguns livros.
3. Pesquisa por título/autor/ID e "Somente disponíveis".
4. Tela de usuários com usuários cadastrados.
5. Tela de empréstimos: registro de um empréstimo, a quantidade "Disponível" do livro diminuindo,
   e a devolução aumentando de volta.
6. As tabelas `livro`, `usuario` e `emprestimo` no MySQL Workbench.
7. A mesma tela de livros rodando com `-Dbiblioteca.persistencia=JDBC` (rodapé mostrando "JDBC").
