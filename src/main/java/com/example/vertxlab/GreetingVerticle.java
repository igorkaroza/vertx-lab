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
