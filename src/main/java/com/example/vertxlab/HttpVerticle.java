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
