# Vert.x Lab Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build a sample Vert.x project with an HTTP server and event bus request/reply pattern for learning purposes.

**Architecture:** Three verticles — MainVerticle deploys HttpVerticle and GreetingVerticle. HttpVerticle serves HTTP routes and forwards requests to GreetingVerticle via the in-memory event bus using request/reply.

**Tech Stack:** Java 21, Maven, Vert.x 4.5.25 (vertx-core, vertx-web)

---

### Task 1: Create pom.xml

**Files:**
- Create: `pom.xml`

**Step 1: Create the Maven POM**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>vertx-lab</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <vertx.version>4.5.25</vertx.version>
        <main.verticle>com.example.vertxlab.MainVerticle</main.verticle>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>io.vertx</groupId>
                <artifactId>vertx-stack-depchain</artifactId>
                <version>${vertx.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>io.vertx</groupId>
            <artifactId>vertx-core</artifactId>
        </dependency>
        <dependency>
            <groupId>io.vertx</groupId>
            <artifactId>vertx-web</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.6.0</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <manifestEntries>
                                        <Main-Class>io.vertx.core.Launcher</Main-Class>
                                        <Main-Verticle>${main.verticle}</Main-Verticle>
                                    </manifestEntries>
                                </transformer>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ServicesResourceTransformer"/>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.0</version>
                <configuration>
                    <mainClass>io.vertx.core.Launcher</mainClass>
                    <arguments>
                        <argument>run</argument>
                        <argument>${main.verticle}</argument>
                    </arguments>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

**Step 2: Verify Maven resolves dependencies**

Run: `mvn dependency:resolve`
Expected: BUILD SUCCESS, vertx-core and vertx-web downloaded.

**Step 3: Commit**

```bash
git add pom.xml
git commit -m "feat: add Maven POM with Vert.x 4.5.25 dependencies"
```

---

### Task 2: Create GreetingVerticle

**Files:**
- Create: `src/main/java/com/example/vertxlab/GreetingVerticle.java`

**Step 1: Create the source directory**

Run: `mkdir -p src/main/java/com/example/vertxlab`

**Step 2: Write GreetingVerticle**

```java
package com.example.vertxlab;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.json.JsonObject;

public class GreetingVerticle extends AbstractVerticle {

    public static final String ADDRESS = "greeting.service";

    @Override
    public void start() {
        vertx.eventBus().<String>consumer(ADDRESS, message -> {
            String name = message.body();
            JsonObject reply = new JsonObject().put("greeting", "Hello, " + name + "!");
            message.reply(reply.encode());
        });

        System.out.println("GreetingVerticle started, listening on: " + ADDRESS);
    }
}
```

**Step 3: Verify it compiles**

Run: `mvn compile`
Expected: BUILD SUCCESS

**Step 4: Commit**

```bash
git add src/main/java/com/example/vertxlab/GreetingVerticle.java
git commit -m "feat: add GreetingVerticle with event bus consumer"
```

---

### Task 3: Create HttpVerticle

**Files:**
- Create: `src/main/java/com/example/vertxlab/HttpVerticle.java`

**Step 1: Write HttpVerticle**

```java
package com.example.vertxlab;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;

public class HttpVerticle extends AbstractVerticle {

    @Override
    public void start(Promise<Void> startPromise) {
        Router router = Router.router(vertx);

        router.get("/").handler(this::handleRoot);
        router.get("/greet/:name").handler(this::handleGreet);

        vertx.createHttpServer()
                .requestHandler(router)
                .listen(8080)
                .onSuccess(server -> {
                    System.out.println("HTTP server started on port " + server.actualPort());
                    startPromise.complete();
                })
                .onFailure(startPromise::fail);
    }

    private void handleRoot(RoutingContext ctx) {
        ctx.response()
                .putHeader("content-type", "application/json")
                .end("{\"message\": \"Welcome to Vert.x Lab!\"}");
    }

    private void handleGreet(RoutingContext ctx) {
        String name = ctx.pathParam("name");

        vertx.eventBus().<String>request(GreetingVerticle.ADDRESS, name)
                .onSuccess(reply -> ctx.response()
                        .putHeader("content-type", "application/json")
                        .end(reply.body()))
                .onFailure(err -> ctx.response()
                        .setStatusCode(500)
                        .putHeader("content-type", "application/json")
                        .end("{\"error\": \"" + err.getMessage() + "\"}"));
    }
}
```

**Step 2: Verify it compiles**

Run: `mvn compile`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/example/vertxlab/HttpVerticle.java
git commit -m "feat: add HttpVerticle with routes and event bus integration"
```

---

### Task 4: Create MainVerticle

**Files:**
- Create: `src/main/java/com/example/vertxlab/MainVerticle.java`

**Step 1: Write MainVerticle**

```java
package com.example.vertxlab;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;

public class MainVerticle extends AbstractVerticle {

    @Override
    public void start(Promise<Void> startPromise) {
        vertx.deployVerticle(new GreetingVerticle())
                .compose(id -> {
                    System.out.println("GreetingVerticle deployed: " + id);
                    return vertx.deployVerticle(new HttpVerticle());
                })
                .onSuccess(id -> {
                    System.out.println("HttpVerticle deployed: " + id);
                    startPromise.complete();
                })
                .onFailure(err -> {
                    System.err.println("Deployment failed: " + err.getMessage());
                    startPromise.fail(err);
                });
    }
}
```

**Step 2: Verify it compiles**

Run: `mvn compile`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add src/main/java/com/example/vertxlab/MainVerticle.java
git commit -m "feat: add MainVerticle to deploy all verticles"
```

---

### Task 5: Verify the application runs

**Step 1: Run with exec:java**

Run: `mvn compile exec:java`
Expected output includes:
```
GreetingVerticle started, listening on: greeting.service
GreetingVerticle deployed: <some-id>
HTTP server started on port 8080
HttpVerticle deployed: <some-id>
```

**Step 2: Test the endpoints**

In a separate terminal:

```bash
curl http://localhost:8080/
# Expected: {"message": "Welcome to Vert.x Lab!"}

curl http://localhost:8080/greet/Igor
# Expected: {"greeting": "Hello, Igor!"}
```

**Step 3: Build and run fat jar**

```bash
mvn package
java -jar target/vertx-lab-1.0.0-SNAPSHOT.jar
```

Expected: Same output as Step 1. Verify endpoints respond the same way.

**Step 4: Add .gitignore and commit**

Create `.gitignore`:
```
target/
.idea/
*.iml
```

```bash
git add .gitignore
git commit -m "chore: add .gitignore"
```
