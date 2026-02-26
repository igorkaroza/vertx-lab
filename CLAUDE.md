# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
mvn compile exec:java          # Run in development (HTTP server on port 8080)
mvn package                    # Build fat JAR
java -jar target/vertx-lab-1.0.0-SNAPSHOT.jar  # Run fat JAR
```

No tests are configured yet.

## Architecture

Vert.x 4.5.25 learning project using Java 21 and Maven. Three verticles communicating via the in-memory event bus:

- **MainVerticle** — entry point, deploys GreetingVerticle first, then HttpVerticle (sequential via `Future.compose()`)
- **HttpVerticle** — HTTP server on port 8080 with vertx-web Router. Routes: `GET /` (welcome), `GET /greet/:name` (event bus request/reply to GreetingVerticle)
- **GreetingVerticle** — event bus consumer on address `"greeting.service"` (constant: `GreetingVerticle.ADDRESS`), replies with JSON greeting

Data flow for `/greet/:name`: HttpVerticle → event bus request → GreetingVerticle → reply → HTTP response.

The fat JAR uses `io.vertx.core.Launcher` as the main class, which deploys `MainVerticle` (configured in pom.xml properties).
