# Produto JPA

Projeto simples desenvolvido para praticar persistência de dados com Spring Data JPA e PostgreSQL. A aplicação contém somente a entidade `Produto`, seu repositório e testes de persistência, sem Controller, Service, DTO ou API REST.

## Tecnologias utilizadas

- Java 17
- Spring Boot 3
- Spring Data JPA
- Maven
- PostgreSQL
- Docker e Docker Compose
- JUnit 5
- AssertJ

## Pré-requisitos

Antes de executar o projeto, tenha instalado:

- Java 17
- Maven
- Docker Desktop com Docker Compose

Todos os comandos abaixo devem ser executados na pasta do projeto, onde está o arquivo `pom.xml`:

```bash
cd produto-jpa
```

## Estrutura do projeto

```text
produto-jpa/
├── src
│   ├── main
│   │   ├── java
│   │   │   └── br/com/produto
│   │   │       ├── ProdutoApplication.java
│   │   │       ├── entity
│   │   │       │   └── Produto.java
│   │   │       └── repository
│   │   │           └── ProdutoRepository.java
│   │   └── resources
│   │       └── application.properties
│   └── test
│       └── java
│           └── br/com/produto
│               └── ProdutoRepositoryTest.java
├── docker-compose.yml
├── Dockerfile
├── pom.xml
├── .gitignore
└── README.md
```

## Configuração do banco de dados

A configuração padrão utilizada pela aplicação é:

| Propriedade | Valor |
|---|---|
| Banco | `produto_db` |
| Usuário | `produto` |
| Senha | `produto123` |
| Porta | `5432` |

Esses valores podem ser sobrescritos pelas variáveis de ambiente `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

## Subindo o PostgreSQL com Docker

Na raiz do projeto, execute:

```bash
docker compose up -d postgres
```

Para verificar os containers:

```bash
docker compose ps
```

Para encerrar o banco:

```bash
docker compose down
```

Para também remover o volume e os dados armazenados:

```bash
docker compose down -v
```

## Executando a aplicação

Com o PostgreSQL em execução:

```bash
mvn spring-boot:run
```

Também é possível gerar e executar o arquivo JAR:

```bash
mvn clean package -DskipTests
java -jar target/produto-jpa-0.0.1-SNAPSHOT.jar
```

Como o projeto não possui camada web, controller, endpoint REST ou rotina em loop, a aplicação apenas inicia o contexto Spring, valida a conexão com o banco e encerra em seguida. Para ela ficar disponível em uma porta HTTP, seria necessário adicionar uma camada web, por exemplo com `spring-boot-starter-web` e controllers.

## Executando os testes

Os testes utilizam `@DataJpaTest` e o PostgreSQL real configurado em `application.properties`. Portanto, o banco deve estar em execução antes dos testes.

```bash
docker compose up -d postgres
mvn test
```

Os testes validam:

- salvamento de produto;
- busca por ID;
- listagem de produtos;
- atualização de produto;
- exclusão de produto.

Cada teste é executado dentro de uma transação com rollback automático.

## Executando tudo com Docker

O `Dockerfile` também empacota e executa a aplicação. Como a aplicação não possui servidor web, o container inicia, conecta no PostgreSQL e encerra após o contexto Spring subir.

Primeiro, gere o JAR:

```bash
mvn clean package -DskipTests
```

Depois, construa a imagem da aplicação:

```bash
docker build -t produto-jpa .
```

Execute o banco:

```bash
docker compose up -d postgres
```

Execute a aplicação conectando-a ao PostgreSQL do Docker:

```bash
docker run --rm \
  --network produto-jpa_default \
  -e DB_URL=jdbc:postgresql://postgres:5432/produto_db \
  -e DB_USERNAME=produto \
  -e DB_PASSWORD=produto123 \
  produto-jpa
```

## Comandos Maven utilizados

```bash
mvn clean
mvn compile
mvn test
mvn clean package
mvn spring-boot:run
```
