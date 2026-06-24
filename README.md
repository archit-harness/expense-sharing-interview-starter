# Expense Sharing API - Interview Starter

A small Spring Boot REST API for recording users, groups, and shared expenses.

This repository is designed for an AI-assisted LLD/backend interview round. The starter app intentionally records expenses but does not calculate balances or settlements. The candidate's task is to add those features.

See [ASSIGNMENT.md](ASSIGNMENT.md) for the coding exercise.

## Prerequisites

- JDK 17 or higher
- Maven 3.9+

Check your local setup:

```bash
java -version
mvn -version
```

## Run locally

```bash
mvn spring-boot:run
```

The API runs at:

```text
http://localhost:8080
```

H2 console is available at:

```text
http://localhost:8080/h2-console
```

Use these settings:

```text
JDBC URL: jdbc:h2:mem:expenses
User: sa
Password:
```

The default database is in-memory. Restarting the app resets local data, which keeps the interview setup repeatable.

## Baseline API

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/users` | Create a user |
| `GET` | `/api/users` | List users |
| `POST` | `/api/groups` | Create a group with members |
| `GET` | `/api/groups/{id}` | Get group details |
| `POST` | `/api/groups/{id}/expenses` | Record a group expense |
| `GET` | `/api/groups/{id}/expenses` | List group expenses |

## Example flow

Create users:

```bash
curl -s -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"displayName":"Ada Lovelace","email":"ada@example.com"}'

curl -s -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"displayName":"Grace Hopper","email":"grace@example.com"}'
```

Create a group:

```bash
curl -s -X POST http://localhost:8080/api/groups \
  -H 'Content-Type: application/json' \
  -d '{"name":"Goa Trip","memberIds":[1,2]}'
```

Record an expense:

```bash
curl -s -X POST http://localhost:8080/api/groups/1/expenses \
  -H 'Content-Type: application/json' \
  -d '{
    "description": "Dinner",
    "amount": 1200,
    "paidByUserId": 1,
    "participantUserIds": [1, 2]
  }'
```

List expenses:

```bash
curl -s http://localhost:8080/api/groups/1/expenses
```

## Run tests

```bash
mvn test
```

## Project layout

```text
src/main/java/com/architharness/expensesharing
├── ExpenseSharingApplication.java
├── common
├── expense
├── group
└── user
```

## Notes for candidates

- AI tools are allowed and encouraged.
- You are expected to understand generated code before submitting it.
- Keep the solution small and focused.
- Prefer clear money-handling rules and tests over broad rewrites.
- Do not add authentication, external services, queues, or a production database.
