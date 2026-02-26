# Vert.x Lab — Sample Learning Project Design

## Goal

A simple Vert.x sample project for learning purposes, demonstrating HTTP server and in-memory event bus request/reply patterns.

## Stack

- Java 21
- Maven
- Vert.x 4.x (vertx-core, vertx-web)

## Project Structure

```
vertx-lab/
├── pom.xml
├── src/main/java/com/example/vertxlab/
│   ├── MainVerticle.java
│   ├── HttpVerticle.java
│   └── GreetingVerticle.java
└── src/main/resources/
```

## Components

### MainVerticle

- Entry point of the application.
- Deploys HttpVerticle and GreetingVerticle via `vertx.deployVerticle()`.
- Logs success/failure of each deployment.

### HttpVerticle

- Creates a Router (vertx-web) with two routes:
  - `GET /` — returns a simple welcome message.
  - `GET /greet/:name` — sends the name to event bus address `"greeting.service"`, returns the reply as JSON.
- Starts an HTTP server on port 8080.

### GreetingVerticle

- Registers a consumer on event bus address `"greeting.service"`.
- Receives a name string, replies with a JSON greeting (e.g., `{"greeting": "Hello, Igor!"}`).

## Data Flow

```
GET /greet/Igor:

Client → HttpVerticle (router) → Event Bus ("greeting.service") → GreetingVerticle
                                                                       ↓
Client ← HttpVerticle ← Event Bus reply ← GreetingVerticle (builds greeting)
```

## Event Bus

In-memory event bus (Vert.x default). No clustering or external dependencies.

## Maven Setup

- Vert.x BOM for version management.
- Dependencies: vertx-core, vertx-web.
- maven-shade-plugin for fat jar (MainVerticle as main class).
- exec-maven-plugin for `mvn compile exec:java` during development.

## Running

- Development: `mvn compile exec:java`
- Fat jar: `mvn package && java -jar target/vertx-lab-1.0.0-SNAPSHOT.jar`
