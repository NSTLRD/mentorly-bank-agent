# Mentorly Bank Agent

An AI agent for a small bank. The backend uses Java 25, Spring Boot 4.2, Spring AI 2.1 and Claude. The frontend uses Angular 22. Keycloak signs the customers in with OAuth2.
The agent reads account data with tools, remembers the conversation, and asks for approval before it moves money.

This is the project from the [Mentorly](https://www.youtube.com/@Mentorly-e3b) series "Mentorly Bank Assistant". Each video has its own tag:

| Tag | Video |
|---|---|
| `video-1` | [Build an AI Agent with Spring Boot 4 and Spring AI](https://youtu.be/kGTHXbWxgco) |
| `video-2` | The Angular frontend |
| `video-3` | OAuth2 and Spring Security with Keycloak |

## Run it

You need Java 25, Maven, Node 24, Docker and an API key from the [Claude Console](https://platform.claude.com/). API calls cost money, so set a spending limit first.

Keycloak, on port 8180. It imports the realm the first time it starts:

```bash
docker compose up -d
```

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

Open http://localhost:4200. It sends you to Keycloak. These demo users exist only in `keycloak/mentorly-bank-realm.json`:

| User | Password | Roles | Can approve a transfer |
|---|---|---|---|
| `ana` | `ana-demo` | `customer`, `transfer` | Yes |
| `luis` | `luis-demo` | `customer` | No, the API answers 403 |

Then try:

- What is my balance?
- How much did I spend on coffee?
- Send 100 dollars to Luis

The Angular dev server sends every `/api` call to the backend (`frontend/proxy.conf.json`), so the browser sees one address and you need no CORS setup.

If you change the realm file, run `docker compose down` and `docker compose up -d` to import it again.

## Security

1. The browser signs in with Authorization Code and PKCE. Only Keycloak sees the password.
2. Every call to the API carries the access token: `Authorization: Bearer ...`. It lasts 5 minutes, and the frontend renews it.
3. Spring Security checks the signature, the issuer, the audience, the expiration time and the customer id. If one fails, the answer is 401.
4. The roles in the token decide what the customer can do. If the role is missing, the answer is 403.
5. The customer id is the `customer_id` claim, which only a Keycloak administrator can edit. The `X-Customer` header of the first videos is gone.

## API

Every endpoint needs a token with the role `customer`.

| Endpoint | Body | Answer |
|---|---|---|
| `GET /api/account` | | `customerId`, `balance`, `movements` |
| `POST /api/chat` | `message` | `text`, `needsApproval` |
| `POST /api/decision` (also needs the role `transfer`) | `approved` | `text`, `needsApproval` |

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
├── security/     The filter chain, the Keycloak roles and the current customer
├── config/       ChatClient and retries
└── exception/    Business errors and the HTTP answer for each one
```

## Frontend structure

```
frontend/src/app
├── core/      The login, the interceptor and the error messages, used by every feature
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
| Security tests with real signed tokens and real HTTP | `SecurityTests`, `FakeKeycloak` |
| `RestTestClient` | `AgentControllerTests` |

In the frontend:

| Practice | Where |
|---|---|
| Signals for state, read-only from outside | `ChatStore` |
| `httpResource` to read, `HttpClient` to change things | `AccountStore`, `AgentApi` |
| The bearer token in one functional interceptor, only for our API | `bearer-interceptor.ts` |
| The access token in memory, never in `localStorage` | `auth.ts` |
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

The 24 backend tests use a local stand-in for the Claude API and another one for Keycloak, and the 20 frontend tests use a fake backend. They need no key and no Docker, and they cost nothing.

## Before production

This is a demo.

- Use HTTPS everywhere. Whoever has a token can use it until it expires.
- `docker compose` runs Keycloak in development mode, with demo passwords. Production needs `start`, a real database and your own users.
- Pending approvals are kept in memory, so they are lost on restart. Save them in your database, with an expiration time.
- The browser forgets the conversation when you reload the page. The agent still remembers it.
