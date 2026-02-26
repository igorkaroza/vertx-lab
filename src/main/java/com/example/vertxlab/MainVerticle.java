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
