# Projeto Biblioteca: JDBC + JPA/Hibernate

Sistema desktop (Java Swing, arquitetura MVC) para cadastro de livros, usuários e controle de
empréstimos, com persistência em MySQL.

- 1ª entrega: persistência com JDBC (`LivroDAOJDBC`, mantida para comparação)
- 2ª entrega: persistência com JPA/Hibernate (`LivroDAOJPA`) + módulo de empréstimos

## Documentação da entrega

- [Comparativo JDBC x JPA (respostas às questões)](docs/COMPARATIVO_JDBC_JPA.md)
- [Alterações na arquitetura](docs/ALTERACOES_ARQUITETURA.md)
- [Evidências de funcionamento](docs/EVIDENCIAS.md)

Arquivos principais pedidos no enunciado:

- `pom.xml`: dependências do JPA/Hibernate e do MySQL
- `src/main/resources/META-INF/persistence.xml`: configuração do JPA
- `src/main/java/modules/livro/model/Livro.java`: entidade mapeada
- `src/main/java/modules/livro/dao/LivroDAOJPA.java`: DAO com JPA
- `src/main/java/modules/livro/dao/LivroDAOJDBC.java`: DAO com JDBC (comparação)

(caminhos relativos à pasta `Projeto-Biblioteca/`)

## Requisitos

- JDK 17 ou superior
- Maven 3.9+ (ou NetBeans/IntelliJ, que já trazem Maven)
- MySQL 8 em execução em `localhost:3306`

## Configuração do banco

O banco `biblioteca` e as tabelas são criados automaticamente
(`createDatabaseIfNotExist=true` + `hibernate.hbm2ddl.auto=update`).

Usuário e senha padrão: `root` / `root`, definidos em
`Projeto-Biblioteca/src/main/resources/META-INF/persistence.xml`. Para usar outros valores, edite
esse arquivo ou passe na execução: `-Ddb.user=SEU_USUARIO -Ddb.password=SUA_SENHA`.

O script de referência das tabelas está em `src/main/resources/sql/schema.sql`.

## Como executar

Na pasta `Projeto-Biblioteca/`:

```
mvn compile exec:java
```

Usando a implementação JDBC para os livros:

```
mvn compile exec:java -Dbiblioteca.persistencia=JDBC
```

Demonstração em console de todas as operações JPA (mostra o SQL gerado pelo Hibernate):

```
mvn compile exec:java -Dexec.mainClass=projeto.biblioteca.DemonstracaoJPA
```

Testes automatizados (usam H2 em memória, não precisam do MySQL):

```
mvn test
```

No **NetBeans**: *File → Open Project*, selecione a pasta `Projeto-Biblioteca` (a que contém o
`pom.xml`) e execute com *Run*.
