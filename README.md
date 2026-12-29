# Mentorly Bank Agent

An AI agent for a small bank. The backend uses Java 25, Spring Boot 4.2, Spring AI 2.1 and Claude. The frontend uses Angular 22.
The agent reads account data with tools, remembers the conversation, and asks for approval before it moves money.

This is the project from the [Mentorly](https://www.youtube.com/@Mentorly-e3b) series "Mentorly Bank Assistant". Each video has its own tag:

| Tag | Video |
|---|---|
| `video-1` | [Build an AI Agent with Spring Boot 4 and Spring AI](https://youtu.be/kGTHXbWxgco) |
| `video-2` | The Angular frontend |

## Run it

You need Java 25, Maven, Node 24 and an API key from the [Claude Console](https://platform.claude.com/). API calls cost money, so set a spending limit first.

The backend, on port 8080:

```bash
export ANTHROPIC_API_KEY=your-key
mvn spring-boot:run
```

The frontend, on port 4200, in another terminal:

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200 and try:

- What is my balance?
- How much did I spend on coffee?
- Send 100 dollars to Luis

The Angular dev server sends every `/api` call to the backend (`frontend/proxy.conf.json`), so the browser sees one address and you need no CORS setup.

## API

| Endpoint | Body | Answer |
|---|---|---|
| `GET /api/account` | | `customerId`, `balance`, `movements` |
| `POST /api/chat` | `message` | `text`, `needsApproval` |
| `POST /api/decision` | `approved` | `text`, `needsApproval` |

## Backend structure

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

## Frontend structure

```
frontend/src/app
├── core/      The interceptor and the error messages, used by every feature
├── account/   Balance and movements
└── chat/      Messages, the approval card and the state of the conversation
```

Folders follow the features of the app, not the type of file, as the [Angular style guide](https://angular.dev/style-guide) recommends.

## Practices used

In the backend:

| Practice | Where |
|---|---|
| Virtual threads (`synchronized` no longer pins them since Java 24) | `application.properties` |
| Null safety with JSpecify `@NullMarked` | `package-info.java` in every package |
| Built-in retries with Spring 7 `@Retryable` | `AccountService.transfer` |
| Optimistic locking with `@Version` | `Account` |
| Compile-time mapping. An unmapped field breaks the build | `MovementMapper`, `pom.xml` |
| Standard error answers with `ProblemDetail` | `GlobalExceptionHandler` |
| `RestTestClient` | `AgentControllerTests` |

In the frontend:

| Practice | Where |
|---|---|
| Signals for state, read-only from outside | `ChatStore` |
| `httpResource` to read, `HttpClient` to change things | `AccountStore`, `AgentApi` |
| The customer header in one functional interceptor | `customer-interceptor.ts` |
| Signal Forms | `MessageForm` |
| `@if`, `@for`, `@let` | every template |
| Types for every answer, and no `any` | `describe-error.ts`, `transfer.ts` |

## Test it

```bash
mvn test
```

```bash
cd frontend && npm test
```

The 14 backend tests use a local stand-in for the Claude API, and the 18 frontend tests use a fake backend. They need no key and cost nothing.

## Before production

This is a demo.

- The customer id comes from a header, and anyone can fake a header. Take it from Spring Security.
- Pending approvals are kept in memory, so they are lost on restart. Save them in your database, with an expiration time.
- The browser forgets the conversation when you reload the page. The agent still remembers it.
