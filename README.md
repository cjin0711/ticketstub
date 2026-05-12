# TicketStub

TicketStub is a Java 17 command-line application for managing support tickets. It is intentionally small, but the codebase is organized like a layered application so the business rules are separated from input/output concerns and can be tested in isolation.

## What It Does

- Create, view, assign, escalate, resolve, close, and delete tickets
- Validate ticket input and enforce a few lifecycle rules
- Detect duplicate tickets based on normalized title and description
- Calculate ticket priority from multiple factors
- Generate summary reports grouped by status, severity, and category
- Seed sample data at startup so the CLI is immediately usable
- Exercise core behavior with JUnit 5 tests

## Tech Stack

- Java 17
- Maven
- JUnit 5

## Running The App

```bash
mvn compile
mvn exec:java
```

## Running Tests

```bash
mvn test
```

## Project Structure

```text
src/main/java/com/ticketstub
|- app/         CLI entrypoint and menu loop
|- model/       Domain objects and enums
|- repository/  In-memory persistence
|- service/     Business rules and orchestration
|- strategy/    Pluggable priority scoring rules
|- exception/   Domain-specific runtime exceptions
```

## Architecture Overview

The application uses a simple layered design:

1. `app` handles console interaction only.
2. `service` contains business logic and coordinates workflows.
3. `repository` stores and retrieves tickets.
4. `model` represents the domain state shared across layers.

The main wiring happens in [`Main.java`](/C:/Users/cjin0/Documents/Java/ticketstub/src/main/java/com/ticketstub/app/Main.java), where dependencies are created manually and passed into the CLI. This keeps the project lightweight without introducing a dependency injection framework.


## Key Components

### `TicketConsoleApp`

Owns the interactive menu loop and translates user input into service calls. It is intentionally state-light, with only simple counters for generated customer and agent IDs during a CLI session.

### `TicketManager`

Owns ticket lifecycle operations:

- create
- assign
- escalate
- resolve
- close
- delete
- recalculate priority

This class is the main coordination point for business rules.

### `ValidationService`

Centralizes field validation for ticket creation so validation rules are not duplicated across callers.

### `DuplicateDetector`

Normalizes title and description before comparing them. This avoids missing duplicates because of casing or whitespace differences.

### `PriorityCalculator`

Combines multiple scoring strategies into one final priority. This is the clearest extensibility point in the system.

### `ReportService`

Generates aggregate views of the current ticket set. It is kept separate from `TicketManager` because reporting is read-oriented behavior rather than lifecycle orchestration.

### `DataSeeder`

Preloads a small set of tickets on startup. This improves developer experience by making the CLI useful immediately without manual setup.