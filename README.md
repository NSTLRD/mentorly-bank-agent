# Mentorly Bank Agent

An AI agent for a small bank, built with Java 25, Spring Boot 4.2, Spring AI 2.1 and Claude.
It reads account data with tools, remembers the conversation, and asks for approval before it moves money.

This is the project from the [Mentorly](https://www.youtube.com/@Mentorly-e3b) video "Build an AI agent with Spring Boot 4".

## Run it

You need Java 25, Maven and an API key from the [Claude Console](https://platform.claude.com/). API calls cost money, so set a spending limit first.

```bash
export ANTHROPIC_API_KEY=your-key
mvn spring-boot:run
```

Open http://localhost:8080 and try:

- What is my balance?
- How much did I spend on coffee?
- Send 100 dollars to Luis

## Project structure

```
com.mentorly.bankagent
├── controller/   Receives the HTTP request and calls the service
├── service/      Business rules, the agent and the pending approvals
├── repository/   Spring Data JPA
├── entity/       Database tables
├── dto/          What goes in and out of the API
├── mapper/       Entity to DTO, with MapStruct
├── tool/         The only methods the model can ask for
├── config/       ChatClient and retries
└── exception/    Business errors and the HTTP answer for each one
```

## Practices used

| Practice | Where |
|---|---|
| Virtual threads (`synchronized` no longer pins them since Java 24) | `application.properties` |
| Null safety with JSpecify `@NullMarked` | `package-info.java` in every package |
| Built-in retries with Spring 7 `@Retryable` | `AccountService.transfer` |
| Optimistic locking with `@Version` | `Account` |
| Compile-time mapping. An unmapped field breaks the build | `MovementMapper`, `pom.xml` |
| Standard error answers with `ProblemDetail` | `GlobalExceptionHandler` |
| `RestTestClient` | `AgentControllerTests` |

## Test it

```bash
mvn test
```

The 12 tests use a local stand-in for the Claude API, so they need no key and cost nothing.

## Before production

This is a demo.

- The customer id comes from a header, and anyone can fake a header. Take it from Spring Security.
- Pending approvals are kept in memory, so they are lost on restart. Save them in your database, with an expiration time.
