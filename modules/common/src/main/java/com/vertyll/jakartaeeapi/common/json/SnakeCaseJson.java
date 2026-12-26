package com.vertyll.jakartaeeapi.common.json;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.json.bind.config.PropertyNamingStrategy;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;

/** Writes and reads the fields of every body in {@code snake_case}, from the names the code has. */
@Provider
public class SnakeCaseJson implements ContextResolver<Jsonb> {
    private final Jsonb jsonb = JsonbBuilder
        .create(new JsonbConfig().withPropertyNamingStrategy(PropertyNamingStrategy.LOWER_CASE_WITH_UNDERSCORES));

    @Override
    public Jsonb getContext(Class<?> type) {
        return jsonb;
    }
}
