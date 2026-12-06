# A05 – PostgreSQL, SQL and Persistence in Java

Recorded technical presentation for **Team Project – IT**, Vistula University (advanced track, grades 4.0–5.0).
Theory of PostgreSQL, SQL and transactions, the three levels of Java persistence (JDBC, JPA/Hibernate,
Spring Data JPA), and a working Spring Boot 3 application on PostgreSQL 16 with live demos, a code walkthrough,
architecture diagrams and integration tests.

## Links

| Material | Link |
|---|---|
| GitHub repository | https://github.com/vistula-team-project-73490/A05-PostgreSQL-Java-Persistence |
| YouTube recording (unlisted) | **TODO: paste the YouTube link after upload** |
| PowerPoint presentation (.pptx, with full speaker notes) | https://github.com/vistula-team-project-73490/A05-PostgreSQL-Java-Persistence/blob/main/presentation/A05_PostgreSQL_Java_Persistence.pptx |

## Authors

| Name | Student ID | GitHub |
|---|---|---|
| Adonisy Musandipa | 73490 | [vistula-team-project-73490](https://github.com/vistula-team-project-73490) |
| Israel Kwatatshey Mukanda | 74104 | [vistula-team-project-74104](https://github.com/vistula-team-project-74104) |

## Individual contributions

| Area | Adonisy Musandipa (73490) | Israel Kwatatshey Mukanda (74104) |
|---|---|---|
| Presenting | Parts 1–3 and 6: PostgreSQL and SQL, transactions, JDBC, best practices (slides 1–27, 49–56, about 60 min) | Parts 4–5: JPA, Hibernate and Spring Data, live demo and tests (slides 28–48, about 61 min) |
| Slides and speaker notes | SQL, transactions, JDBC, best-practice sections | JPA/Spring Data, architecture, demo and testing sections |
| Source code | Flyway migrations (`V1`–`V3`), `jdbc/SalesReportDao`, SQL demo scripts in `sql/` | JPA entities, repositories, services, REST controllers, `DemoService` |
| Tests | `SchemaAndMappingTest`, `SalesReportDaoTest`, `OrderServiceTest` | `ApiTest`, `NPlusOneTest`, `OptimisticLockingTest`, test base class |
| Architecture and docs | ER diagram, persistence stack, README | Architecture, sequence, lifecycle and N+1 diagrams, docker-compose, recording guide |

> Adjust this table so it matches how you actually split the work.

## Contents of the presentation (about 120 minutes, 56 slides)

1. **PostgreSQL and SQL** – relational model, normalisation, PostgreSQL history and internals, data types and constraints, our schema, joins and aggregation, CTEs and window functions, indexes, EXPLAIN ANALYZE
2. **Transactions** – ACID, MVCC, isolation levels, pessimistic vs optimistic locking, Flyway migrations
3. **JDBC** – the Java persistence stack, JDBC, PreparedStatement and SQL injection, JDBC transactions and batching, HikariCP, Spring JdbcTemplate
4. **JPA, Hibernate and Spring Data** – object-relational mapping, entities, relationships, persistence context and entity lifecycle, lazy loading and N+1, JPQL/Criteria/native SQL, Spring Data repositories, `@Transactional`
5. **Live demo, code and tests** – architecture, project layout, 7 live demos, integration tests
6. **Best practices** – comparison of persistence approaches, pitfalls, security and operations, checklist, takeaways

The per-slide timing plan and the demo commands are in [docs/RECORDING_GUIDE.md](docs/RECORDING_GUIDE.md).

## Repository structure

```
README.md
presentation/A05_PostgreSQL_Java_Persistence.pptx   slides with full speaker notes
docs/RECORDING_GUIDE.md                              timing plan, demo commands, checklist
docs/diagrams/                                       Mermaid sources (*.mmd) + images (*.png)
screenshots/                                         EXPLAIN demo, reports, schema (real PostgreSQL 16 output)
demo/
  pom.xml                     Spring Boot 3.3.5, Java 21
  docker-compose.yml          PostgreSQL 16 (+ test database shop_test) and pgAdmin
  docker/init/01-test-db.sql  creates shop_test on first start
  demo.sh, requests.http      live-demo requests (curl / IntelliJ HTTP client)
  sql/explain-demo.sql        index vs no index on 500 000 rows
  sql/transactions-demo.sql   rollback, row locks, MVCC snapshot, SELECT ... FOR UPDATE
  src/main/java/pl/vistula/shop/
    domain/       Customer, Product, CustomerOrder, OrderItem, EventLog (JPA entities)
    repository/   Spring Data JPA repositories (derived queries, JOIN FETCH, EntityGraph, @Modifying)
    jdbc/         SalesReportDao – plain JDBC: CTE + window functions, batch insert
    service/      OrderService, ProductService, DemoService, DTO records, exceptions
    web/          REST controllers, ApiExceptionHandler (RFC 7807 problem details)
  src/main/resources/
    application.yml
    db/migration/V1__create_schema.sql, V2__seed_data.sql, V3__add_event_log.sql
  src/test/java/pl/vistula/shop/   6 integration test classes + IntegrationTest base class
```

## Architecture

![Architecture](docs/diagrams/architecture.png)

| Layer | Responsibility |
|---|---|
| web | REST controllers, Bean Validation, DTO records, errors as RFC 7807 problem details |
| service | business rules and `@Transactional` boundaries |
| repository / jdbc | Spring Data JPA for business data; plain JDBC for reports and bulk inserts |
| database | PostgreSQL 16; schema owned by Flyway; Hibernate runs with `ddl-auto=validate` |

More diagrams: [ER diagram](docs/diagrams/er-diagram.png) · [persistence stack](docs/diagrams/persistence-stack.png) ·
[entity lifecycle](docs/diagrams/entity-lifecycle.png) · [place-order sequence](docs/diagrams/place-order-sequence.png) ·
[N+1 problem](docs/diagrams/n-plus-one.png)

## Running the application

Requirements: **JDK 21**, **Maven 3.9+** (or IntelliJ IDEA, which bundles Maven), **Docker Desktop**.

```bash
cd demo
docker compose up -d          # PostgreSQL 16 on localhost:5432 (user/password: shop/shop)
mvn test                      # integration tests against the real database shop_test
mvn spring-boot:run           # application on http://localhost:8080
```

To print every SQL statement (useful for the N+1 demo):

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=sql
```

pgAdmin (optional): http://localhost:5050 – login `admin@example.com` / `admin`, server host `db`, user `shop`, password `shop`.

> The test database `shop_test` is created by `docker/init/01-test-db.sql` only when the PostgreSQL volume is
> created for the first time. If you started an older version of the container before, run `docker compose down -v` once.

### REST API

| Method | Path | Shows |
|---|---|---|
| GET | `/api/products?category=&page=&size=` | Spring Data paging, derived query |
| GET | `/api/products/{id}` | |
| PUT | `/api/products/{id}/price` `{"price", "version"}` | optimistic locking (409 on stale version) |
| POST | `/api/orders` `{"customerId", "items":[{"productId","quantity"}]}` | one transaction, 409 + rollback when out of stock |
| GET | `/api/orders/{id}` | `@EntityGraph` |
| GET | `/api/customers/{id}/orders` | `JOIN FETCH` |
| GET | `/api/reports/revenue-by-category` | JDBC, CTE + window function |
| GET | `/api/reports/top-customers?limit=5` | JDBC, `RANK() OVER (PARTITION BY ...)` |
| GET | `/api/demo/n-plus-one?customerId=1` | SQL statement counts: lazy loading vs JOIN FETCH |
| POST | `/api/demo/batch?rows=5000` | JDBC batch vs JPA `saveAll` timing |

### Live demos

| Demo | Command |
|---|---|
| 1 Startup, Flyway, validation | `mvn spring-boot:run`, then `docker compose exec db psql -U shop -d shop -c "SELECT * FROM flyway_schema_history"` |
| 2 CRUD, paging, DTOs | `./demo.sh crud` |
| 3 Transaction commit / rollback | `./demo.sh order` (+ `sql/transactions-demo.sql` in two psql windows) |
| 4 N+1 vs JOIN FETCH | `./demo.sh nplus1` (expected for seed data: 15 statements vs 1) |
| 5 Optimistic locking | `./demo.sh locking` |
| 6 Reports and query plans | `./demo.sh reports`, `docker compose exec db psql -U shop -d shop -f /sql/explain-demo.sql` |
| 7 JDBC batch vs JPA | `./demo.sh batch` |

On Windows run `demo.sh` in Git Bash, or use `requests.http` in IntelliJ IDEA / VS Code (REST Client).

## Tests

`mvn test` runs 6 integration test classes against the real PostgreSQL database `shop_test`. The base class
`IntegrationTest` cleans and re-migrates the database with Flyway once per run, so every run starts from the same seed data.

| Test class | Checks |
|---|---|
| `SchemaAndMappingTest` | 3 migrations applied, mapping validated, seed counts, derived queries, CHECK constraint |
| `OrderServiceTest` | order with items and total, stock decrement, full rollback on out-of-stock, 404 cases |
| `OptimisticLockingTest` | stale entity save fails, stale client version rejected |
| `NPlusOneTest` | lazy loading uses more statements than orders; JOIN FETCH uses exactly 1 |
| `SalesReportDaoTest` | native report = JPQL aggregate, shares sum to 100 %, ranking, batch insert |
| `ApiTest` | 201, 400, 404, 409 responses and paging via MockMvc |

## What was verified while preparing the materials

- All Flyway migrations, the report queries, the stock update and the EXPLAIN demo were run on a real
  **PostgreSQL 16** server (see `screenshots/`).
- The main Java sources were type-checked with `javac` (Java 21).
- The full Maven build (`mvn test`) needs internet access to download dependencies and Docker for PostgreSQL;
  **run it once before recording**.

## References

1. PostgreSQL 16 Documentation – https://www.postgresql.org/docs/16/
2. Jakarta Persistence 3.1 Specification – https://jakarta.ee/specifications/persistence/3.1/
3. Hibernate ORM 6 User Guide – https://hibernate.org/orm/documentation/
4. Spring Data JPA Reference – https://docs.spring.io/spring-data/jpa/reference/
5. Spring Framework – Transaction Management – https://docs.spring.io/spring-framework/reference/data-access/transaction.html
6. Flyway Documentation – https://documentation.red-gate.com/flyway
7. HikariCP – About Pool Sizing – https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing
8. Codd, E. F. (1970). A Relational Model of Data for Large Shared Data Banks. *Communications of the ACM*, 13(6). https://doi.org/10.1145/362384.362685
9. Kleppmann, M. (2017). *Designing Data-Intensive Applications*. O'Reilly.
10. Mihalcea, V. (2016). *High-Performance Java Persistence*. https://vladmihalcea.com/books/high-performance-java-persistence/
11. OWASP Top 10 – Injection – https://owasp.org/Top10/

## Use of AI tools

AI tools were used, as permitted by the assignment, to help prepare the slides, speaker notes, diagrams and
source code. All content was reviewed, run and tested by the authors.
