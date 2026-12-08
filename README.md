# EV Charging Network – MVP Part 1 – Group 2

## Scope
This in-memory Java project implements the static business objects Station, ChargingPoint and Customer, with create/read operations and readable `toString()` methods. It contains five epic-wise feature files with explicit examples of 10 stations, 33 charging points (2–5 per station) and 5 customers. StationManager and CustomerManager manage the objects. Rates and point statuses are initialized as static data so that owner and customer read scenarios are supported; changing them during operation is deferred. Registration retains a salted password hash, without a login workflow. No GUI, database, payments or charging sessions are required in this iteration.

## Run in IntelliJ
1. Extract the ZIP and open the project folder or `pom.xml` via File > Open.
2. Select the team's agreed Oracle OpenJDK in Project Structure (the source is compatible with Java 21 or newer). Configure Maven and reload the project.
3. Enable the Cucumber for Java and Gherkin plugins.
4. Run Maven > Lifecycle > test to execute the Cucumber and JUnit tests. Reports are generated in `target/`.
5. Run `org.example.charging.Main` in `src/main/java` independently of the tests.

If Maven is installed on the command line, use `mvn clean verify` and then `java -jar target/Project-MVP1_Group2-1.0-SNAPSHOT.jar`.

## Structure
- `src/main/java`: domain objects, managers and standalone demo
- `src/test/java`: step definitions, Cucumber runner and additional JUnit tests
- `src/test/resources/features`: BDD requirements organized by epic
- `docs/TRACEABILITY.md`: scope and user story mapping
- `docs/TEST-RESULTS.md`: verification status
- `docs/demo-output.txt`: actual standalone console output

Scenarios have independent initial state. Station creation is incremental: a new station may temporarily have fewer than two points; completed example stations contain two to five points, and the maximum is enforced. Point IDs are local to the station. Prices use BigDecimal. No password is included in console output. Local IntelliJ settings and generated build output are excluded.

This revision was prepared with AI assistance; review and follow the course rules for declaring assistance.
