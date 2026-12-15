# ledger-demo

A small Spring Boot accounts and transfers API. It exists as a target for
[grizzly-review](https://github.com/joshuabare/grizzly-review), my AI pull-request
reviewer: pull requests against this repo show what the reviewer catches.

- `GET /accounts`: the caller's accounts
- `GET /accounts/{id}`: one account, only if the caller owns it
- `POST /transfers`: move money between accounts (ownership, amount and funds checked in one transaction)

The `X-User-Id` header stands in for real authentication.

## Run it

Needs Java 21 and Maven.

```bash
mvn spring-boot:run
curl -H "X-User-Id: alice" localhost:8080/accounts
```
