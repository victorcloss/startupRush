# Startup Rush

A Spring Boot web app that runs pitch tournaments between startups. You register startups, put 4 or 8 of them in a tournament, and they face off in knockout battles round by round until one is crowned champion.

Built solo in April 2025.

## What it does

- **Startups:** create, edit, delete and reset startups (name, slogan, founding year). Every startup starts with 70 points.
- **Tournaments:** pick the startups, start the tournament, and the app pairs them into battles. It only starts with a power of 2 (4 or 8), and moves to the next round when every battle is done.
- **Battles:** during a battle you apply events to each startup, and each one changes its score:
  - convincing pitch: +6
  - good user traction: +3
  - product with bugs: -4
  - angry investor: -6
  - fake news in the pitch: -8

  Each event can be applied once per startup per battle. When you finish the battle, the higher score wins and gets +30. A tie triggers a random "shark fight" tiebreaker that gives the winner +2 before the +30.
- **Market analysis:** a dashboard per startup that turns its points, wins and events into simulated metrics (investment risk and return, funding stage from Pre-seed to Series C+).

## Stack

- Java 21, Spring Boot 3.4 (Web, Data JPA, Thymeleaf)
- H2 in-memory database, Hibernate
- Lombok, Maven wrapper

## How it is organized

```
controller/   HTTP routes and Thymeleaf views (startups, tournaments, rounds, battles, market analysis)
service/      business rules: scoring, battle resolution, round progression
repository/   Spring Data JPA repositories
model/        JPA entities: Startup, Tournament, Round, Battle, StartupBattle (join entity with per-battle events)
enums/        tournament, round and battle status
exception/    global exception handler
```

## Run it

```bash
./mvnw spring-boot:run
```

Then open http://localhost:8080. The H2 console is at http://localhost:8080/h2 (JDBC URL `jdbc:h2:mem:startupdb`).

## What I would do next

- Unit tests for the scoring and round logic in `BattleService` and `TournamentService` (JUnit 5 + Mockito)
- Fix the Thymeleaf layout (the `layout:decorate` pages need the `thymeleaf-layout-dialect` dependency)
- Swap `System.out` debug prints for SLF4J logging
