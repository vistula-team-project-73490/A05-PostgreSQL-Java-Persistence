# Recording guide – A05 PostgreSQL, SQL and Persistence in Java

Target length: **at least 120 minutes** (advanced track). The speaker notes add up to about 121 minutes at a calm
pace, including about 3 extra minutes for each live demo. **Check the final video length before uploading.**

## Before recording (do this a day before)

1. Install JDK 21, Maven 3.9+ (or use IntelliJ IDEA) and Docker Desktop.
2. Start the database and run the tests – this also downloads all Maven dependencies:

   ```bash
   cd demo
   docker compose up -d
   mvn test                     # expect: Tests run: 20, Failures: 0, Errors: 0
   ```

   If anything fails, fix it before recording (the error message usually names the file and line).
3. Start the app once and run every demo: `mvn spring-boot:run`, then `./demo.sh` in a second terminal.
4. For a clean recording, reset the data first: `docker compose down -v && docker compose up -d`
   (the app re-creates schema and seed data on the next start).
5. Terminal font size 18+, IDE presentation mode (IntelliJ: View → Appearance → Enter Presentation Mode).
6. Recording: OBS Studio or PowerPoint *Record*, 1920×1080, headset microphone.
7. Each speaker says their name and student ID at the start of their part.

## Who presents what

- **Speaker A – Adonisy Musandipa (73490):** slides 1–27 and 49–56 (PostgreSQL and SQL, transactions, JDBC, best practices) – about 60 min.
- **Speaker B – Israel Kwatatshey Mukanda (74104):** slides 28–48 (JPA, Hibernate, Spring Data, live demo, tests) – about 61 min.

The parts can be recorded separately and joined into one video.

## Live-demo commands (Speaker B)

| Slide | What to run |
|---|---|
| 39 | Show the project in the IDE; `docker compose up -d` |
| 40 | `mvn spring-boot:run` (point at Flyway lines), then `docker compose exec db psql -U shop -d shop -c "SELECT version, description, success FROM flyway_schema_history"` |
| 41 | `./demo.sh crud` |
| 42 | `./demo.sh order` (optional: restart with `-Dspring-boot.run.profiles=sql` to show BEGIN/UPDATE/ROLLBACK) |
| 43 | restart with `mvn spring-boot:run -Dspring-boot.run.profiles=sql`, then `./demo.sh nplus1`; scroll the SQL log |
| 44 | `./demo.sh locking` |
| 45 | `./demo.sh reports`, then `docker compose exec db psql -U shop -d shop -f /sql/explain-demo.sql` |
| 46 | `./demo.sh batch` – read out both times |
| 48 | `mvn test` (stop the app first or run it in another terminal – tests use the separate database shop_test) |

Optional extra for slide 18–20 (Speaker A): open two psql windows and follow `sql/transactions-demo.sql`.

## Slide timing plan

| # | Slide | Speaker | Min | Cumulative | Live |
|---|---|---|---|---|---|
| 1 | Title slide | A | 1 | 1 |  |
| 2 | Agenda – about 120 minutes | A | 2 | 3 |  |
| 3 | Why this topic matters | A | 2 | 5 |  |
| 4 | What you will be able to do after this talk | A | 1 | 6 |  |
| 5 | Section 01 – PostgreSQL and SQL | A | 1 | 7 |  |
| 6 | The relational model in one slide | A | 2 | 9 |  |
| 7 | Normalisation: store each fact once | A | 2 | 11 |  |
| 8 | PostgreSQL: the open-source relational database | A | 1 | 12 |  |
| 9 | How PostgreSQL works inside | A | 2 | 14 |  |
| 10 | Data types and constraints | A | 2 | 16 |  |
| 11 | Our schema (Flyway migration V1) | A | 2 | 18 |  |
| 12 | Querying: joins and aggregation | A | 2 | 20 |  |
| 13 | Advanced SQL: CTEs and window functions | A | 2 | 22 |  |
| 14 | Indexes: the most important performance tool | A | 2 | 24 |  |
| 15 | Reading query plans: EXPLAIN ANALYZE | A | 2 | 26 |  |
| 16 | Section 02 – Transactions and concurrency | A | 1 | 27 |  |
| 17 | ACID transactions | A | 2 | 29 |  |
| 18 | MVCC: how PostgreSQL isolates transactions | A | 2 | 31 |  |
| 19 | Isolation levels in PostgreSQL | A | 2 | 33 |  |
| 20 | Locking: pessimistic vs optimistic | A | 2 | 35 |  |
| 21 | Schema migrations with Flyway | A | 2 | 37 |  |
| 22 | Section 03 – JDBC | A | 1 | 38 |  |
| 23 | The Java persistence stack | A | 2 | 40 |  |
| 24 | JDBC: talking SQL directly | A | 2 | 42 |  |
| 25 | PreparedStatement and SQL injection | A | 2 | 44 |  |
| 26 | JDBC transactions, batching and connection pools | A | 2 | 46 |  |
| 27 | Spring JdbcTemplate: JDBC without the boilerplate | A | 2 | 48 |  |
| 28 | Section 04 – JPA, Hibernate and Spring Data | B | 1 | 49 |  |
| 29 | Object-relational mapping: the idea | B | 2 | 51 |  |
| 30 | JPA entities: mapping a table to a class | B | 2 | 53 |  |
| 31 | Mapping relationships | B | 2 | 55 |  |
| 32 | The persistence context and entity lifecycle | B | 2 | 57 |  |
| 33 | Fetching: lazy loading and the N+1 problem | B | 2 | 59 |  |
| 34 | Querying with JPA: JPQL, Criteria, native SQL | B | 2 | 61 |  |
| 35 | Spring Data JPA repositories | B | 2 | 63 |  |
| 36 | @Transactional in Spring | B | 2 | 65 |  |
| 37 | Section 05 – Live demo, code and tests | B | 1 | 66 |  |
| 38 | Application architecture | B | 2 | 68 |  |
| 39 | Tech stack and project layout | B | 1 | 69 | live |
| 40 | Demo 1 – startup: Flyway and Hibernate validation | B | 4 | 73 | live |
| 41 | Demo 2 – REST CRUD, paging and DTOs | B | 4 | 77 | live |
| 42 | Demo 3 – placing an order: commit and rollback | B | 5 | 82 | live |
| 43 | Demo 4 – N+1 queries vs JOIN FETCH | B | 5 | 87 | live |
| 44 | Demo 5 – optimistic locking | B | 5 | 92 | live |
| 45 | Demo 6 – reports with JDBC and query plans | B | 5 | 97 | live |
| 46 | Demo 7 – bulk inserts: JDBC batch vs JPA saveAll | B | 5 | 102 | live |
| 47 | Testing strategy: integration tests on real PostgreSQL | B | 2 | 104 |  |
| 48 | What the tests check | B | 5 | 109 | live |
| 49 | Section 06 – Best practices | A | 1 | 110 |  |
| 50 | Which persistence approach when? | A | 2 | 112 |  |
| 51 | Common pitfalls and how to avoid them | A | 2 | 114 |  |
| 52 | Security and operations | A | 2 | 116 |  |
| 53 | Checklist for your next Java + PostgreSQL project | A | 2 | 118 |  |
| 54 | Key takeaways | A | 1 | 119 |  |
| 55 | References | A | 1 | 120 |  |
| 56 | Thank you | A | 1 | 121 |  |

## Upload and submission

1. YouTube → Upload, visibility **Unlisted**. Title: `A05 – PostgreSQL, SQL and Persistence in Java – Adonisy Musandipa (73490), Israel Kwatatshey Mukanda (74104)`.
2. Put the GitHub link in the video description and the YouTube link in `README.md`.
3. Submit in Plato: GitHub repository URL, YouTube URL, PowerPoint URL (all three are in the README).
4. Deadline: Wednesday 9 December 2026, 23:59 Warsaw time.
