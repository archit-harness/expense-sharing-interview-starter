# AI-Assisted Coding Exercise - Expense Sharing API

You will extend an existing Spring Boot REST API for recording group expenses. AI tools such as Cursor, Copilot, Claude, ChatGPT, or similar tools are allowed.

Focus on one feature end-to-end: understand the existing code, design the change, implement it, test it, and explain your decisions.

## Setup before the interview

- Install JDK 17+
- Install Maven 3.9+
- Clone this repository
- Run:

```bash
mvn test
mvn spring-boot:run
```

Confirm the baseline API works:

```bash
curl -s http://localhost:8080/api/users
```

It should return:

```json
[]
```

The app uses an in-memory H2 database by default, so local data resets when the app restarts.

If the app does not start, fix local environment issues before the interview so the session can focus on design and implementation.

## Existing starter behavior

The starter API supports:

- creating users
- creating groups with members
- recording expenses inside a group
- listing expenses for a group

Baseline endpoints:

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/users` | Create a user |
| `GET` | `/api/users` | List users |
| `POST` | `/api/groups` | Create a group with members |
| `GET` | `/api/groups/{id}` | Get group details |
| `POST` | `/api/groups/{id}/expenses` | Record a group expense |
| `GET` | `/api/groups/{id}/expenses` | List group expenses |

The starter records who paid and which group members participated in each expense. It does not calculate who owes whom.

## Task - Balances and settlements

Add balance calculation and settlement tracking to this expense sharing API.

For this exercise, expenses are split equally among their participants.

Example:

- Ada pays `1200`
- Participants are Ada and Grace
- Each person's share is `600`
- Ada is owed `600`
- Grace owes `600`

You may choose the exact DTO shapes, but the APIs must clearly expose group balances and allow settlements/payments to be recorded.

## Requirements

### 1. Calculate group balances

Add:

```http
GET /api/groups/{id}/balances
```

Expected behavior:

- Return each group member's net balance.
- Positive balance means the user should receive money.
- Negative balance means the user owes money.
- Zero means settled.
- Use `BigDecimal` for money calculations.
- Do not use `double` or `float` for money.
- Return `404` if the group does not exist.

Example response:

```json
{
  "groupId": 1,
  "balances": [
    {
      "userId": 1,
      "displayName": "Ada Lovelace",
      "netBalance": 600.00
    },
    {
      "userId": 2,
      "displayName": "Grace Hopper",
      "netBalance": -600.00
    }
  ]
}
```

### 2. Suggest settlements

Add:

```http
GET /api/groups/{id}/settlement-suggestions
```

Expected behavior:

- Return a list of suggested payments that would settle the group.
- Each suggestion should include:
  - payer
  - receiver
  - amount
- Suggestions should be deterministic.
- Try to minimize the number of payments where practical.
- Return `404` if the group does not exist.

Example response:

```json
{
  "groupId": 1,
  "suggestions": [
    {
      "fromUserId": 2,
      "toUserId": 1,
      "amount": 600.00
    }
  ]
}
```

### 3. Record payments

Add:

```http
POST /api/groups/{id}/payments
```

Example request:

```json
{
  "fromUserId": 2,
  "toUserId": 1,
  "amount": 600.00
}
```

Expected behavior:

- Persist the payment.
- A payment reduces the payer's outstanding balance and the receiver's receivable balance.
- Both users must be members of the group.
- Amount must be positive.
- Return `404` if the group or user does not exist.
- Return `400` if amount is invalid.
- Return `400` if either user is outside the group.
- Return `409` for invalid payment semantics, such as paying yourself.

### 4. List payments

Add:

```http
GET /api/groups/{id}/payments
```

Expected behavior:

- Return payments recorded for the group.
- Include payer, receiver, amount, and timestamp.
- Return `404` if the group does not exist.

### 5. Update balance calculation to include payments

Balances and settlement suggestions must account for both:

- recorded expenses
- recorded payments

Example:

Before payment:

```text
Ada: +600
Grace: -600
```

After Grace pays Ada `600`:

```text
Ada: 0
Grace: 0
```

## Important business rules

- Money must be represented with `BigDecimal`.
- Rounding rules must be explicit and consistent.
- The sum of all member net balances should be zero, allowing for documented rounding handling.
- Expenses are split equally among listed participants.
- Payers and participants must be group members.
- Payments must be between two different group members.
- Invalid request bodies should return `400 Bad Request`.
- Missing resources should return `404 Not Found`.
- Invalid state or business conflicts should return `409 Conflict`.

## Non-goals

Do not spend time on:

- authentication or authorization
- currencies or FX conversion
- recurring expenses
- percentage/custom split modes
- external databases
- queues or event streaming
- frontend UI

## Hints

- Start by reading `ExpenseService`, `GroupService`, and the existing integration tests.
- Keep ledger data immutable where possible: expenses and payments can be stored as facts, while balances are derived.
- Consider a small service dedicated to balance calculation.
- Be careful with division and rounding when an amount does not split evenly.
- Add tests for:
  - simple two-person expense
  - three-person expense
  - payment reducing balances
  - users outside the group
  - invalid amount

## How we evaluate

We care about engineering judgment more than prompt-writing.

Strong submissions usually show:

- clear understanding of the existing codebase
- safe money handling with `BigDecimal`
- readable balance calculation logic
- deterministic settlement suggestions
- useful tests for happy paths and edge cases
- reasonable REST API behavior and status codes
- small, focused changes
- ability to explain tradeoffs and AI-generated code

We do not expect a production-grade financial ledger in this exercise.

## Suggested manual test flow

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
  -d '{"description":"Dinner","amount":1200,"paidByUserId":1,"participantUserIds":[1,2]}'
```

After implementing the assignment, check balances:

```bash
curl -s http://localhost:8080/api/groups/1/balances
```

Record a payment:

```bash
curl -s -X POST http://localhost:8080/api/groups/1/payments \
  -H 'Content-Type: application/json' \
  -d '{"fromUserId":2,"toUserId":1,"amount":600}'
```

Check that balances are now settled:

```bash
curl -s http://localhost:8080/api/groups/1/balances
```

## Submission

After the round, push your changes to a public GitHub repository or share a zip with the interviewer.

Do not commit secrets, credentials, IDE-specific local files, or generated build output.
