# Project Portfolio API

Sistema para gerenciamento de portfólio de projetos, desenvolvido com Spring Boot.

## Como executar

### Com Docker (recomendado)

Pré-requisito: [Docker](https://www.docker.com/products/docker-desktop/) instalado.

```bash
docker-compose up --build
```

A API estará disponível em `http://localhost:8080`.

### Sem Docker

Pré-requisitos: Java 21 e PostgreSQL instalados.

1. Crie o banco de dados:
```bash
psql -U postgres -c "CREATE DATABASE portfolio_db;"
```

2. Suba a aplicação:
```bash
./mvnw spring-boot:run
```

## Documentação

Acesse o Swagger após subir a aplicação:

```
http://localhost:8080/swagger-ui.html
```

## Autenticação

A API utiliza Basic Authentication. Use as credenciais abaixo no Swagger (botão **Authorize**):

- **Usuário:** `admin`
- **Senha:** `admin123`

> A API de membros (`/external-api/members`) é pública e não requer autenticação.

## Executando os testes

```bash
./mvnw test
```

## Tecnologias

- Java 21
- Spring Boot 3.4.5
- Spring Security (Basic Auth)
- Spring Data JPA + Hibernate
- PostgreSQL
- Swagger / OpenAPI